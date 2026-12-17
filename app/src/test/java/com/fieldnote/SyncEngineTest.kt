package com.fieldnote

import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class SyncEngineTest {
    private val rows = mutableMapOf<String, Visit>()
    private val receipts = mutableSetOf<String>()
    private var attempts = 0
    private var unavailable = false
    private var afterReceipt: suspend (String) -> Unit = {}

    private val store = object : SyncStore {
        override suspend fun claim(id: String): Visit? {
            val visit = rows[id]?.takeUnless { it.syncStatus == SyncStatus.SYNCED } ?: return null
            return visit.copy(syncStatus = SyncStatus.SYNCING).also { rows[id] = it }
        }
        override suspend fun accepted(id: String) {
            rows[id] = rows.getValue(id).copy(syncStatus = SyncStatus.SYNCED)
        }
        override suspend fun failed(id: String, reason: String) {
            rows[id] = rows.getValue(id).copy(syncStatus = SyncStatus.FAILED)
        }
    }
    private val engine = SyncEngine(store) {
        attempts++
        if (unavailable) throw IOException()
        receipts.add(it.id)
        afterReceipt(it.id)
    }

    private fun add(id: String = "a", status: SyncStatus = SyncStatus.PENDING) {
        rows[id] = Visit(id, "Test", Outcome.ORDER, "", 0L, status)
    }

    @Test fun success() = runTest {
        add()
        assertEquals(Delivery.DONE, engine.sync("a"))
        assertEquals(SyncStatus.SYNCED, rows.getValue("a").syncStatus)
        assertTrue(receipts.contains("a"))
    }

    @Test fun failureThenRetry() = runTest {
        add()
        unavailable = true
        assertEquals(Delivery.RETRY, engine.sync("a"))
        assertEquals(SyncStatus.FAILED, rows.getValue("a").syncStatus)
        unavailable = false
        assertEquals(Delivery.DONE, engine.sync("a"))
        assertEquals(2, attempts)
    }

    @Test fun interruptedSyncIsRecovered() = runTest {
        add(status = SyncStatus.SYNCING)
        engine.sync("a")
        assertEquals(SyncStatus.SYNCED, rows.getValue("a").syncStatus)
    }

    @Test fun acceptedButInterruptedUploadDoesNotDuplicateReceipt() = runTest {
        add()
        afterReceipt = { throw CancellationException() }
        try {
            engine.sync("a")
            fail("Cancellation must propagate")
        } catch (_: CancellationException) {
            assertEquals(SyncStatus.SYNCING, rows.getValue("a").syncStatus)
        }
        afterReceipt = {}
        engine.sync("a")
        assertEquals(2, attempts)
        assertEquals(1, receipts.size)
    }

    @Test fun syncedRowsAreSkipped() = runTest {
        add(status = SyncStatus.SYNCED)
        engine.sync("a")
        assertEquals(0, attempts)
    }

    @Test fun secondVisitCanSyncWhileFirstIsSuspended() = runTest {
        add()
        val started = CompletableDeferred<Unit>()
        val resume = CompletableDeferred<Unit>()
        afterReceipt = { if (it == "a") { started.complete(Unit); resume.await() } }
        val first = async { engine.sync("a") }
        started.await()
        add("b")
        engine.sync("b")
        resume.complete(Unit)
        first.await()
        assertEquals(setOf("a", "b"), receipts)
        assertTrue(rows.values.all { it.syncStatus == SyncStatus.SYNCED })
    }
}
