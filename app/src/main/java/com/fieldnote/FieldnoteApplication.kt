package com.fieldnote

import android.app.Application
import android.util.Log
import androidx.room.Room
import kotlinx.coroutines.*

class AppContainer(app: Application) {
    private val database = Room.databaseBuilder(app, AppDatabase::class.java, "fieldnote.db").build()
    val preferences = SyncPreferences(app)
    val repository = VisitRepository(database.visits(), SyncScheduler(app))
    val engine = SyncEngine(RoomSyncStore(database), FakeVisitApi(database.visits(), preferences))
}

class FieldnoteApplication : Application() {
    val container by lazy { AppContainer(this) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        scope.launch {
            try {
                container.repository.reconcile()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.w("Fieldnote", "Unable to reschedule outstanding work", e)
            }
        }
    }
}
