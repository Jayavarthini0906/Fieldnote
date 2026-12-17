package com.fieldnote

import androidx.room.withTransaction

class RoomSyncStore(private val db: AppDatabase) : SyncStore {
    private val dao = db.visits()

    // A restarted worker can reclaim its own interrupted SYNCING row.
    override suspend fun claim(id: String): Visit? = db.withTransaction {
        if (dao.begin(id) == 1) dao.find(id) else null
    }

    override suspend fun accepted(id: String) = dao.complete(id, System.currentTimeMillis())
    override suspend fun failed(id: String, reason: String) = dao.fail(id, reason)
}
