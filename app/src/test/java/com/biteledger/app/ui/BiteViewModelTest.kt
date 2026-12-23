package com.biteledger.app.ui

import com.biteledger.app.data.BiteDao
import com.biteledger.app.data.EntryEntity
import com.biteledger.app.data.FriendEntity
import com.biteledger.app.data.TYPE_FOOD
import com.biteledger.app.data.TYPE_RECEIVED
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class BiteViewModelTest {
    private lateinit var dispatcher: TestDispatcher
    private lateinit var dao: FakeBiteDao
    private lateinit var viewModel: BiteViewModel

    @Before
    fun setUp() {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        dao = FakeBiteDao()
        viewModel = BiteViewModel(dao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addFood_thenUndo_removesTheAddedEntry() = runTest(dispatcher) {
        runCurrent() // Complete the ViewModel's initial Myself check.

        viewModel.addFood(friendId = 10L)
        runCurrent()

        val added = dao.entryRows.value.single()
        assertEquals(TYPE_FOOD, added.type)
        assertEquals(FOOD_PRICE, added.amount)

        viewModel.undo(added.id)
        runCurrent()

        assertEquals(emptyList<EntryEntity>(), dao.entryRows.value)
    }

    @Test
    fun toggleDailyFood_addsThenRemovesThenAddsAgain() = runTest(dispatcher) {
        runCurrent()

        viewModel.toggleDailyFood(friendId = 10L)
        runCurrent()
        assertEquals(1, dao.entryRows.value.size)

        viewModel.toggleDailyFood(friendId = 10L)
        runCurrent()
        assertEquals(emptyList<EntryEntity>(), dao.entryRows.value)

        viewModel.toggleDailyFood(friendId = 10L)
        runCurrent()
        assertEquals(1, dao.entryRows.value.size)
    }

    @Test
    fun toggleDailyFood_persistsLatestAddAndUndoDirection() = runTest(dispatcher) {
        dao.friendRows.value = listOf(FriendEntity(id = 10L, name = "Person"))
        runCurrent()

        viewModel.toggleDailyFood(10L)
        runCurrent()
        assertEquals(true, dao.friendRows.value.first { it.id == 10L }.lastDailyActionAdded)

        viewModel.toggleDailyFood(10L)
        runCurrent()
        val undone = dao.friendRows.value.first { it.id == 10L }
        assertEquals(false, undone.lastDailyActionAdded)
        assertEquals(true, undone.lastDailyActionAt > 0)
    }

    @Test
    fun addFoodOnDate_calledTwice_createsOnlyOneDailyEntry() = runTest(dispatcher) {
        runCurrent()
        val date = LocalDate.now()

        viewModel.addFoodOnDate(friendId = 10L, date = date)
        runCurrent()
        viewModel.addFoodOnDate(friendId = 10L, date = date)
        runCurrent()

        assertEquals(1, dao.entryRows.value.size)
        assertEquals(TYPE_FOOD, dao.entryRows.value.single().type)
    }

    @Test
    fun orderDailyGroups_pinsLatestAddAtTopAndLatestUndoAtBottom() {
        val rows = listOf(
            FriendRow(FriendEntity(id = 1, name = "Zulu", lastDailyActionAt = System.currentTimeMillis(), lastDailyActionAdded = true), 0, true),
            FriendRow(FriendEntity(id = 2, name = "Alpha"), 0, true),
            FriendRow(FriendEntity(id = 3, name = "Charlie", lastDailyActionAt = System.currentTimeMillis() + 1, lastDailyActionAdded = false), 0, false),
            FriendRow(FriendEntity(id = 4, name = "Bravo"), 0, false)
        )

        val (added, notAdded) = orderDailyGroups(rows)

        assertEquals(listOf(1L, 2L), added.map { it.friend.id })
        assertEquals(listOf(4L, 3L), notAdded.map { it.friend.id })
    }

    @Test
    fun orderDailyGroups_sortsBySecondaryNameWhenPresent() {
        val rows = listOf(
            FriendRow(FriendEntity(id = 1, name = "Original Z", secondaryName = "Beta"), 0, false),
            FriendRow(FriendEntity(id = 2, name = "Original A", secondaryName = "Alpha"), 0, false)
        )

        val (_, notAdded) = orderDailyGroups(rows)

        assertEquals(listOf(2L, 1L), notAdded.map { it.friend.id })
    }

    @Test
    fun receive_addsPaymentEntryWithoutChangingFoodEntries() = runTest(dispatcher) {
        runCurrent()
        viewModel.addFood(friendId = 10L)
        runCurrent()

        viewModel.receive(friendId = 10L, amount = 50, note = "  Cash  ")
        runCurrent()

        assertEquals(2, dao.entryRows.value.size)
        val payment = dao.entryRows.value.single { it.type == TYPE_RECEIVED }
        assertEquals(50, payment.amount)
        assertEquals("Cash", payment.note)
    }

    private class FakeBiteDao : BiteDao {
        val friendRows = MutableStateFlow<List<FriendEntity>>(emptyList())
        val entryRows = MutableStateFlow<List<EntryEntity>>(emptyList())
        private var nextFriendId = 1L
        private var nextEntryId = 1L

        override fun friends(): Flow<List<FriendEntity>> = friendRows
        override fun entries(): Flow<List<EntryEntity>> = entryRows
        override suspend fun friendById(friendId: Long): FriendEntity? = friendRows.value.firstOrNull { it.id == friendId }
        override suspend fun entryById(entryId: Long): EntryEntity? = entryRows.value.firstOrNull { it.id == entryId }
        override fun entriesFor(friendId: Long): Flow<List<EntryEntity>> =
            MutableStateFlow(entryRows.value.filter { it.friendId == friendId })

        override suspend fun hasFoodEntryBetween(friendId: Long, start: Long, end: Long): Boolean =
            entryRows.value.any {
                it.friendId == friendId && it.type == TYPE_FOOD && it.timestamp >= start && it.timestamp < end
            }

        override suspend fun foodEntryIdBetween(friendId: Long, start: Long, end: Long): Long? =
            entryRows.value.filter {
                it.friendId == friendId && it.type == TYPE_FOOD && it.timestamp >= start && it.timestamp < end
            }.maxByOrNull { it.timestamp }?.id

        override suspend fun insertFriend(friend: FriendEntity): Long {
            val id = nextFriendId++
            friendRows.value = friendRows.value + friend.copy(id = id)
            return id
        }

        override suspend fun updateFriend(friend: FriendEntity) {
            friendRows.value = friendRows.value.map { if (it.id == friend.id) friend else it }
        }

        override suspend fun insertEntry(entry: EntryEntity): Long {
            val id = nextEntryId++
            entryRows.value = entryRows.value + entry.copy(id = id)
            return id
        }

        override suspend fun updateEntry(entry: EntryEntity) {
            entryRows.value = entryRows.value.map { if (it.id == entry.id) entry else it }
        }

        override suspend fun deleteEntry(entry: EntryEntity) {
            entryRows.value = entryRows.value.filterNot { it.id == entry.id }
        }

        override suspend fun deleteEntryById(id: Long) {
            entryRows.value = entryRows.value.filterNot { it.id == id }
        }

        override suspend fun deleteFriend(id: Long) {
            friendRows.value = friendRows.value.filterNot { it.id == id }
            entryRows.value = entryRows.value.filterNot { it.friendId == id }
        }
    }
}
