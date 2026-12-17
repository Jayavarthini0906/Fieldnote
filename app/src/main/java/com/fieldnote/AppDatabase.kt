package com.fieldnote

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(visit: Visit): Long

    @Query("SELECT * FROM visits WHERE createdAt >= :start AND createdAt < :end ORDER BY createdAt DESC")
    fun today(start: Long, end: Long): Flow<List<Visit>>

    @Query("SELECT * FROM visits WHERE id = :id")
    suspend fun find(id: String): Visit?

    @Query("SELECT id FROM visits WHERE syncStatus != 'SYNCED'")
    suspend fun outstanding(): List<String>

    @Query("UPDATE visits SET syncStatus='SYNCING', lastError=NULL WHERE id=:id AND syncStatus!='SYNCED'")
    suspend fun begin(id: String): Int

    @Query("UPDATE visits SET syncStatus='SYNCED', syncedAt=:time, lastError=NULL WHERE id=:id")
    suspend fun complete(id: String, time: Long)

    @Query("UPDATE visits SET syncStatus='FAILED', retryCount=retryCount+1, lastError=:reason WHERE id=:id AND syncStatus='SYNCING'")
    suspend fun fail(id: String, reason: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun acknowledge(receipt: ServerReceipt): Long
}

@Database(entities = [Visit::class, ServerReceipt::class], version = 2, autoMigrations = [AutoMigration(from = 1, to = 2)])
abstract class AppDatabase : RoomDatabase() {
    abstract fun visits(): VisitDao
}
