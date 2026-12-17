package com.fieldnote

import java.io.IOException

interface SyncStore {
    suspend fun claim(id: String): Visit?
    suspend fun accepted(id: String)
    suspend fun failed(id: String, reason: String)
}

fun interface VisitApi {
    suspend fun upload(visit: Visit)
}

enum class Delivery { DONE, RETRY }

class SyncEngine(private val store: SyncStore, private val api: VisitApi) {
    suspend fun sync(id: String): Delivery {
        val visit = store.claim(id) ?: return Delivery.DONE
        try {
            api.upload(visit)
        } catch (error: IOException) {
            store.failed(id, error.message ?: "Upload failed")
            return Delivery.RETRY
        }
        store.accepted(id)
        return Delivery.DONE
    }
}
