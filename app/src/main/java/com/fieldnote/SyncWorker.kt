package com.fieldnote

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val id = inputData.getString("id") ?: return Result.failure()
        val engine = (applicationContext as FieldnoteApplication).container.engine
        // Replacement can overlap cancellation. A bounded lock pool avoids retaining IDs.
        return locks[Math.floorMod(id.hashCode(), locks.size)].withLock {
            try {
                when (engine.sync(id)) {
                    Delivery.DONE -> Result.success()
                    Delivery.RETRY -> Result.retry()
                }
            } catch (_: SQLiteException) {
                Result.retry()
            }
        }
    }

    private companion object {
        val locks = Array(32) { Mutex() }
    }
}
