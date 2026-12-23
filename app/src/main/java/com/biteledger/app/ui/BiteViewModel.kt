package com.biteledger.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.biteledger.app.data.BiteDao
import com.biteledger.app.data.EntryEntity
import com.biteledger.app.data.FriendEntity
import com.biteledger.app.data.TYPE_FOOD
import com.biteledger.app.data.TYPE_RECEIVED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

const val FOOD_PRICE = 25

data class FriendRow(val friend: FriendEntity, val owed: Int, val foodToday: Boolean) {
    val advanceDays: Int get() = if (owed < 0) -owed / FOOD_PRICE else 0
}

/** Emitted after an entry is added so the UI can offer Undo. */
data class UndoEvent(val entryId: Long, val message: String)

class BiteViewModel(private val dao: BiteDao) : ViewModel() {

    private val dailyFoodLocks = ConcurrentHashMap<Long, Mutex>()

    init {
        viewModelScope.launch {
            val existingFriends = dao.friends().first()
            if (existingFriends.none { it.name.equals("Myself", ignoreCase = true) }) {
                dao.insertFriend(FriendEntity(name = "Myself"))
            }
        }
    }

    private val _events = MutableSharedFlow<UndoEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<UndoEvent> = _events.asSharedFlow()

    val allEntries: StateFlow<List<EntryEntity>> = dao.entries()
        .map { rows -> rows.sortedByDescending { it.timestamp } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Positive balance is owed; negative balance is advance credit.
    val friends: StateFlow<List<FriendRow>> = combine(dao.friends(), dao.entries()) { friends, entries ->
        val today = LocalDate.now(ZoneId.systemDefault())
        friends.map { f ->
            val mine = entries.filter { it.friendId == f.id }
            val isSelf = f.name.equals("Myself", ignoreCase = true)
            FriendRow(
                friend = f,
                owed = if (isSelf) 0 else mine.sumOf { if (it.type == TYPE_FOOD) it.amount else -it.amount },
                foodToday = mine.any { it.type == TYPE_FOOD && dayOf(it.timestamp) == today }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalOwed: StateFlow<Int> = friends
        .map { rows -> rows.sumOf { it.owed.coerceAtLeast(0) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun entriesFor(friendId: Long): Flow<List<EntryEntity>> = dao.entriesFor(friendId)

    fun addFriend(name: String, secondaryName: String = "") {
        val clean = displayName(name)
        if (clean.isEmpty()) return
        val secondary = secondaryName.trim().takeIf { it.isNotEmpty() }?.let(::displayName)
        viewModelScope.launch { dao.insertFriend(FriendEntity(name = clean, secondaryName = secondary)) }
    }

    fun updateFriendDetails(friendId: Long, name: String, secondaryName: String) {
        val clean = displayName(name)
        if (clean.isEmpty()) return
        val secondary = secondaryName.trim().takeIf { it.isNotEmpty() }?.let(::displayName)
        viewModelScope.launch {
            dao.friendById(friendId)?.let { current ->
                dao.updateFriend(current.copy(name = clean, secondaryName = secondary))
            }
        }
    }

    fun addFood(friendId: Long, amount: Int = FOOD_PRICE, note: String = "Food", timestamp: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            val id = dao.insertEntry(
                EntryEntity(friendId = friendId, type = TYPE_FOOD, amount = amount, note = note.trim(), timestamp = timestamp)
            )
            _events.emit(UndoEvent(id, "${money(amount)} added"))
        }
    }

    fun addFoodOnDate(friendId: Long, date: LocalDate) {
        val zone = ZoneId.systemDefault()
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val timestamp = date.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        viewModelScope.launch {
            if (dao.hasFoodEntryBetween(friendId, start, end)) return@launch
            val id = dao.insertEntry(EntryEntity(friendId = friendId, type = TYPE_FOOD, amount = FOOD_PRICE, note = "Food", timestamp = timestamp))
            _events.emit(UndoEvent(id, "${money(FOOD_PRICE)} added"))
        }
    }

    /** Toggles the standard ₹25 food entry for this person and local calendar day. */
    fun toggleDailyFood(friendId: Long) {
        viewModelScope.launch {
            val lock = dailyFoodLocks.getOrPut(friendId) { Mutex() }
            lock.withLock {
                val zone = ZoneId.systemDefault()
                val today = LocalDate.now(zone)
                val start = today.atStartOfDay(zone).toInstant().toEpochMilli()
                val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
                val existingId = dao.foodEntryIdBetween(friendId, start, end)
                val actionTime = System.currentTimeMillis()
                if (existingId != null) {
                    dao.deleteEntryById(existingId)
                    dao.friendById(friendId)?.let { dao.updateFriend(it.copy(lastDailyActionAt = actionTime, lastDailyActionAdded = false)) }
                } else {
                    val id = dao.insertEntry(
                        EntryEntity(friendId = friendId, type = TYPE_FOOD, amount = FOOD_PRICE, note = "Food", timestamp = actionTime)
                    )
                    dao.friendById(friendId)?.let { dao.updateFriend(it.copy(lastDailyActionAt = actionTime, lastDailyActionAdded = true)) }
                    _events.emit(UndoEvent(id, "${money(FOOD_PRICE)} added"))
                }
            }
        }
    }

    fun receive(friendId: Long, amount: Int, note: String) {
        viewModelScope.launch {
            val id = dao.insertEntry(
                EntryEntity(friendId = friendId, type = TYPE_RECEIVED, amount = amount, note = note.trim(), timestamp = System.currentTimeMillis())
            )
            _events.emit(UndoEvent(id, "${money(amount)} received"))
        }
    }

    /** A payment reduces outstanding debt first; any remainder becomes advance credit. */
    fun settle(friendId: Long, owed: Int) {
        if (owed <= 0) return
        receive(friendId, owed, "Settled")
    }

    fun saveEdit(entry: EntryEntity, amount: Int, note: String) {
        viewModelScope.launch { dao.updateEntry(entry.copy(amount = amount, note = note.trim())) }
    }

    fun deleteEntry(entry: EntryEntity) {
        viewModelScope.launch {
            dao.deleteEntry(entry)
            markDailyFoodUndoneIfToday(entry)
        }
    }

    fun undo(entryId: Long) {
        viewModelScope.launch {
            val entry = dao.entryById(entryId) ?: return@launch
            dao.deleteEntryById(entryId)
            markDailyFoodUndoneIfToday(entry)
        }
    }

    private suspend fun markDailyFoodUndoneIfToday(entry: EntryEntity) {
        if (entry.type != TYPE_FOOD || dayOf(entry.timestamp) != LocalDate.now(ZoneId.systemDefault())) return
        dao.friendById(entry.friendId)?.let {
            dao.updateFriend(it.copy(lastDailyActionAt = System.currentTimeMillis(), lastDailyActionAdded = false))
        }
    }

    fun removeFriend(friendId: Long) {
        viewModelScope.launch { dao.deleteFriend(friendId) }
    }

    companion object {
        fun factory(dao: BiteDao) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = BiteViewModel(dao) as T
        }

        private fun dayOf(ts: Long): LocalDate =
            Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).toLocalDate()
    }
}
