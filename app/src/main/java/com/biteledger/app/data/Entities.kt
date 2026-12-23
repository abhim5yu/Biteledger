package com.biteledger.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val TYPE_FOOD = "food"
const val TYPE_RECEIVED = "received"

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val secondaryName: String? = null,
    @ColumnInfo(defaultValue = "0") val lastDailyActionAt: Long = 0,
    @ColumnInfo(defaultValue = "0") val lastDailyActionAdded: Boolean = false
)

@Entity(
    tableName = "entries",
    foreignKeys = [ForeignKey(
        entity = FriendEntity::class,
        parentColumns = ["id"],
        childColumns = ["friendId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("friendId")]
)
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val friendId: Long,
    val type: String,
    val amount: Int,
    val note: String,
    val timestamp: Long
)
