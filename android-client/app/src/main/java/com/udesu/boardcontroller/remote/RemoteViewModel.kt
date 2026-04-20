package com.udesu.boardcontroller.remote

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.udesu.boardcontroller.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.json.Json
import java.util.UUID

data class UiState(
    val endpoint: String,
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val latestInfo: String = "Not connected"
)

class RemoteViewModel(application: Application) : AndroidViewModel(application) {
    private val json = Json { ignoreUnknownKeys = true }
    private val configStore = RemoteConfigStore(application)
    private var socketClient = createSocket(configStore.getEndpoint())

    private val _endpoint = MutableStateFlow(configStore.getEndpoint())
    private val _latestInfo = MutableStateFlow("Disconnected")
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)

    val uiState: StateFlow<UiState> = combine(
        _endpoint,
        _connectionState,
        _latestInfo
    ) { endpoint, state, latestInfo ->
            UiState(
                endpoint = endpoint,
                connectionState = state,
                latestInfo = latestInfo
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UiState(endpoint = _endpoint.value)
        )

    private var lastCommandType: String? = null
    private var lastCommandTimeMs: Long = 0L

    fun start() {
        socketClient.connect()
    }

    fun reconnect() {
        socketClient.reconnect()
    }

    fun updateEndpoint(endpoint: String) {
        configStore.setEndpoint(endpoint)
        _endpoint.value = endpoint
        socketClient.disconnect()
        socketClient = createSocket(endpoint)
        socketClient.connect()
    }

    fun sendPrev() {
        sendPagingCommand(CommandType.PREV)
    }

    fun sendNext() {
        sendPagingCommand(CommandType.NEXT)
    }

    fun onSwipe(deltaX: Float, deltaY: Float, widthPx: Float) {
        val minDistance = widthPx * 0.18f
        if (kotlin.math.abs(deltaX) < minDistance) return
        if (kotlin.math.abs(deltaX) <= kotlin.math.abs(deltaY) * 1.5f) return

        if (deltaX < 0) {
            sendPagingCommand(CommandType.NEXT)
        } else {
            sendPagingCommand(CommandType.PREV)
        }
    }

    private fun sendPagingCommand(type: String) {
        val now = System.currentTimeMillis()
        if (lastCommandType == type && now - lastCommandTimeMs < BuildConfig.COMMAND_DEBOUNCE_MS) {
            _latestInfo.value = "Debounced $type"
            return
        }

        val message = CommandEnvelope(
            type = type,
            id = UUID.randomUUID().toString(),
            ts = now,
            payload = emptyMap()
        )

        val isSent = socketClient.send(json.encodeToString(CommandEnvelope.serializer(), message))
        if (isSent) {
            lastCommandType = type
            lastCommandTimeMs = now
            _latestInfo.value = "Sent $type"
        } else {
            _latestInfo.value = "Send failed: not connected"
        }
    }

    private fun createSocket(endpoint: String): RemoteSocketClient {
        return RemoteSocketClient(
            endpoint = endpoint,
            onMessage = { raw -> _latestInfo.value = "Received: $raw" },
            onStateChanged = { state -> _connectionState.value = state }
        )
    }

    override fun onCleared() {
        socketClient.disconnect()
        super.onCleared()
    }
}
