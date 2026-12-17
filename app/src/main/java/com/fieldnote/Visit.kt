package com.fieldnote

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class SyncStatus { PENDING, SYNCING, SYNCED, FAILED }

enum class Outcome(val label: String) {
    ORDER("Order placed"), NO_ORDER("No order"), FOLLOW_UP("Follow-up"), CLOSED("Shop closed")
}

@Entity(tableName = "visits", indices = [Index("createdAt"), Index("syncStatus")])
data class Visit(
    @PrimaryKey val id: String,
    val shopName: String,
    val outcome: Outcome,
    val note: String,
    val createdAt: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val retryCount: Int = 0,
    val lastError: String? = null,
    val syncedAt: Long? = null,
    val photo: String? = null
)

@Entity
data class ServerReceipt(@PrimaryKey val visitId: String, val receivedAt: Long)
