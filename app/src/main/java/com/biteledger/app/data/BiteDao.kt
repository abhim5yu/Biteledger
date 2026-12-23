package com.biteledger.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BiteDao {
    @Query("SELECT * FROM friends ORDER BY name COLLATE NOCASE")
    fun friends(): Flow<List<FriendEntity>>

    @Query("SELECT * FROM friends WHERE id = :friendId LIMIT 1")
    suspend fun friendById(friendId: Long): FriendEntity?

    @Query("SELECT * FROM entries")
    fun entries(): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entries WHERE id = :entryId LIMIT 1")
    suspend fun entryById(entryId: Long): EntryEntity?

    @Query("SELECT * FROM entries WHERE friendId = :friendId ORDER BY timestamp DESC")
    fun entriesFor(friendId: Long): Flow<List<EntryEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM entries WHERE friendId = :friendId AND type = 'food' AND timestamp >= :start AND timestamp < :end)")
    suspend fun hasFoodEntryBetween(friendId: Long, start: Long, end: Long): Boolean

    @Query("SELECT id FROM entries WHERE friendId = :friendId AND type = 'food' AND timestamp >= :start AND timestamp < :end ORDER BY timestamp DESC LIMIT 1")
    suspend fun foodEntryIdBetween(friendId: Long, start: Long, end: Long): Long?

    @Insert
    suspend fun insertFriend(friend: FriendEntity): Long

    @Insert
    suspend fun insertEntry(entry: EntryEntity): Long

    @Update
    suspend fun updateFriend(friend: FriendEntity)

    @Update
    suspend fun updateEntry(entry: EntryEntity)

    @Delete
    suspend fun deleteEntry(entry: EntryEntity)

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)

    @Query("DELETE FROM friends WHERE id = :id")
    suspend fun deleteFriend(id: Long)
}
