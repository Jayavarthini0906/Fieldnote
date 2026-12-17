package com.fieldnote

import java.time.LocalDate
import java.time.ZoneId

fun interface Schedule {
    suspend fun enqueue(id: String, retry: Boolean)
}

class VisitRepository(private val dao: VisitDao, private val schedule: Schedule) {
    fun today(date: LocalDate, zone: ZoneId) = dao.today(
        date.atStartOfDay(zone).toInstant().toEpochMilli(),
        date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    )

    suspend fun save(visit: Visit): Boolean {
        require(visit.shopName.isNotBlank() && visit.shopName.length <= 100 && visit.note.length <= 500)
        if (dao.insert(visit) == -1L) {
            // The same draft may be restored after a committed save.
            val saved = checkNotNull(dao.find(visit.id))
            check(saved.shopName == visit.shopName && saved.outcome == visit.outcome && saved.note == visit.note && saved.photo == visit.photo)
        }
        return try {
            schedule.enqueue(visit.id, false)
            true
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
    }

    suspend fun reconcile(retry: Boolean = false) {
        dao.outstanding().forEach { id ->
            val failed = retry && dao.find(id)?.syncStatus == SyncStatus.FAILED
            schedule.enqueue(id, failed)
        }
    }
}
