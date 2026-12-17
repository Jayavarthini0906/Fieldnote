package com.fieldnote

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncScheduler(private val context: Context) : Schedule {
    override suspend fun enqueue(id: String, retry: Boolean) {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setInputData(workDataOf("id" to id))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        val policy = if (retry) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
        withContext(Dispatchers.IO) {
            WorkManager.getInstance(context).enqueueUniqueWork("visit-$id", policy, request).result.get()
        }
    }
}
