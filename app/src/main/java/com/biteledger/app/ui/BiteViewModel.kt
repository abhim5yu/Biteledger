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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

const val FOOD_PRICE = 25

data class FriendRow(val friend: FriendEntity, val owed: Int, val foodToday: Boolean)

/** Emitted after an entry is added so the UI can offer Undo. */
data class UndoEvent(val entryId: Long, val message: String)

class BiteViewModel(private val dao: BiteDao) : ViewModel() {

    private val _events = MutableSharedFlow<UndoEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<UndoEvent> = _events.asSharedFlow()

    val allEntries: StateFlow<List<EntryEntity>> = dao.entries()
        .map { rows -> rows.sortedByDescending { it.timestamp } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val friends: StateFlow<List<FriendRow>> = combine(dao.friends(), dao.entries()) { friends, entries ->
        val today = LocalDate.now()
        friends.map { f ->
            val mine = entries.filter { it.friendId == f.id }
            FriendRow(
                friend = f,
                owed = mine.sumOf { if (it.type == TYPE_FOOD) it.amount else -it.amount },
                foodToday = mine.any { it.type == TYPE_FOOD && dayOf(it.timestamp) == today }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalOwed: StateFlow<Int> = friends
        .map { rows -> rows.sumOf { it.owed.coerceAtLeast(0) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun entriesFor(friendId: Long): Flow<List<EntryEntity>> = dao.entriesFor(friendId)

    fun addFriend(name: String) {
        val clean = displayName(name)
        if (clean.isEmpty()) return
        viewModelScope.launch { dao.insertFriend(FriendEntity(name = clean)) }
    }

    fun addFood(friendId: Long, amount: Int = FOOD_PRICE, note: String = "Food") {
        viewModelScope.launch {
            val id = dao.insertEntry(
                EntryEntity(
                    friendId = friendId,
                    type = TYPE_FOOD,
                    amount = amount,
                    note = note.trim(),
                    timestamp = System.currentTimeMillis()
                )
            )
            _events.emit(UndoEvent(id, "${money(amount)} added"))
        }
    }

    fun receive(friendId: Long, amount: Int, note: String) {
        viewModelScope.launch {
            val id = dao.insertEntry(
                EntryEntity(
                    friendId = friendId,
                    type = TYPE_RECEIVED,
                    amount = amount,
                    note = note.trim(),
                    timestamp = System.currentTimeMillis()
                )
            )
            _events.emit(UndoEvent(id, "${money(amount)} received"))
        }
    }

    /** Records a payment equal to the full amount owed. */
    fun settle(friendId: Long, owed: Int) {
        if (owed <= 0) return
        receive(friendId, owed, "Settled")
    }

    fun saveEdit(entry: EntryEntity, amount: Int, note: String) {
        viewModelScope.launch { dao.updateEntry(entry.copy(amount = amount, note = note.trim())) }
    }

    fun deleteEntry(entry: EntryEntity) {
        viewModelScope.launch { dao.deleteEntry(entry) }
    }

    fun undo(entryId: Long) {
        viewModelScope.launch { dao.deleteEntryById(entryId) }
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
