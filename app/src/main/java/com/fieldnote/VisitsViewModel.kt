package com.fieldnote

import android.app.Application
import android.net.*
import androidx.compose.runtime.*
import androidx.lifecycle.*
import java.time.*
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*

data class Day(val date: LocalDate, val zone: ZoneId)
data class Journal(val day: Day, val visits: List<Visit>)

@OptIn(ExperimentalCoroutinesApi::class)
class VisitsViewModel(app: Application, private val state: SavedStateHandle) : AndroidViewModel(app) {
    private val container = (app as FieldnoteApplication).container
    private val repository = container.repository
    private val sharing = SharingStarted.WhileSubscribed(5000)
    val failure = container.preferences.failure.stateIn(viewModelScope, sharing, false)
    val palette = container.preferences.palette.stateIn(viewModelScope, sharing, "Indigo")

    fun usePalette(name: String) {
        action { container.preferences.setPalette(name) }
    }

    val online = connectivity(app).stateIn(viewModelScope, sharing, false)
    val journal = flow {
        while (true) {
            val zone = ZoneId.systemDefault()
            emit(Day(LocalDate.now(zone), zone))
            delay(1000)
        }
    }.distinctUntilChanged().flatMapLatest { day ->
        repository.today(day.date, day.zone).map { Journal(day, it) }
    }.stateIn(viewModelScope, sharing, null)

    val draft = state.getStateFlow<String?>("draft", null)
    val name = state.getStateFlow("name", "")
    val note = state.getStateFlow("note", "")
    val photo = state.getStateFlow<String?>("photo", null)
    fun attach(file: String?) { if (!saving) state["photo"] = file }
    val outcome = state.getStateFlow<Outcome?>("outcome", null)
    var invalidAttempts by mutableIntStateOf(0)
        private set
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    fun notified() { message = null }
    fun name(value: String) { if (!saving && value.length <= 100) state["name"] = value }
    fun note(value: String) { if (!saving && value.length <= 500) state["note"] = value }
    fun choose(value: Outcome) { if (!saving) state["outcome"] = value }

    fun open() {
        if (draft.value != null) return
        invalidAttempts = 0
        attach(null)
        name("")
        note("")
        state["outcome"] = null
        error = null
        state["draft"] = UUID.randomUUID().toString()
    }

    fun hasChanges() = name.value.isNotBlank() || note.value.isNotBlank() ||
        outcome.value != null || photo.value != null

    fun close() { if (!saving) state["draft"] = null }

    fun save() {
        if (saving) return
        val id = draft.value ?: return
        val shop = name.value.trim()
        val result = outcome.value
        if (shop.isEmpty() || result == null) {
            invalidAttempts++
            return
        }
        invalidAttempts = 0
        saving = true
        error = null
        viewModelScope.launch {
            try {
                val queued = repository.save(Visit(id, shop, result, note.value.trim(), System.currentTimeMillis(), photo = photo.value))
                state["draft"] = null
                message = if (queued) "Visit saved on this device" else "Saved locally. Use Retry now to schedule sync."
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                error = "Couldn’t save this visit. Check available storage and try again."
            } finally {
                saving = false
            }
        }
    }

    private var settingWrite: Job? = null

    fun simulate(enabled: Boolean) {
        val previous = settingWrite
        settingWrite = action {
            previous?.join()
            container.preferences.setFailure(enabled)
        }
    }
    fun retry() {
        action {
            settingWrite?.join()
            repository.reconcile(retry = true)
            message = if (online.value) "Sync requested" else "Sync queued until you’re online"
        }
    }

    private fun action(block: suspend () -> Unit): Job =
        viewModelScope.launch {
            try { block() } catch (e: Exception) {
                if (e is CancellationException) throw e
                message = "Couldn’t complete that action. Please try again."
            }
        }
}

private fun connectivity(app: Application) = callbackFlow {
    val manager = app.getSystemService(ConnectivityManager::class.java)
    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            trySend(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
        }
        override fun onLost(network: Network) { trySend(false) }
    }
    manager.registerDefaultNetworkCallback(callback)
    awaitClose { manager.unregisterNetworkCallback(callback) }
}
