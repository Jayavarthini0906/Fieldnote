package com.fieldnote

import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

class FakeVisitApi(private val dao: VisitDao, private val preferences: SyncPreferences) : VisitApi {
    override suspend fun upload(visit: Visit) {
        delay(1200)
        if (preferences.failure.first()) throw IOException("Simulated server failure")
        // The UUID is the idempotency key. An existing receipt counts as success.
        dao.acknowledge(ServerReceipt(visit.id, System.currentTimeMillis()))
    }
}
