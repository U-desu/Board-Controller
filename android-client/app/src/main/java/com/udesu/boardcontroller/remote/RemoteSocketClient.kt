package com.udesu.boardcontroller.remote

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

enum class ConnectionState {
    CONNECTING,
    CONNECTED,
    DISCONNECTED
}

class RemoteSocketClient(
    private val endpoint: String,
    private val onMessage: (String) -> Unit,
    private val onStateChanged: (ConnectionState) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private val _state = MutableStateFlow(ConnectionState.DISCONNECTED)
    val state: StateFlow<ConnectionState> = _state.asStateFlow()

    private var socket: WebSocket? = null
    private var reconnectJob: Job? = null
    private var heartbeatJob: Job? = null
    private var manualClose = false

    fun connect() {
        manualClose = false
        reconnectJob?.cancel()
        _state.value = ConnectionState.CONNECTING
        onStateChanged(ConnectionState.CONNECTING)

        val request = Request.Builder().url(endpoint).build()
        socket = httpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                _state.value = ConnectionState.CONNECTED
                onStateChanged(ConnectionState.CONNECTED)
                startHeartbeat(webSocket)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                onMessage(text)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                _state.value = ConnectionState.DISCONNECTED
                onStateChanged(ConnectionState.DISCONNECTED)
                stopHeartbeat()
                if (!manualClose) scheduleReconnect()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _state.value = ConnectionState.DISCONNECTED
                onStateChanged(ConnectionState.DISCONNECTED)
                stopHeartbeat()
                if (!manualClose) scheduleReconnect()
            }
        })
    }

    fun disconnect() {
        manualClose = true
        reconnectJob?.cancel()
        stopHeartbeat()
        socket?.close(1000, "manual disconnect")
        socket = null
        _state.value = ConnectionState.DISCONNECTED
        onStateChanged(ConnectionState.DISCONNECTED)
    }

    fun reconnect() {
        disconnect()
        connect()
    }

    fun send(message: String): Boolean {
        return socket?.send(message) == true
    }

    private fun scheduleReconnect() {
        if (reconnectJob?.isActive == true) return
        reconnectJob = scope.launch {
            delay(1500)
            connect()
        }
    }

    private fun startHeartbeat(webSocket: WebSocket) {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (true) {
                delay(5000)
                webSocket.send("""{"type":"ping","id":"heartbeat","ts":${System.currentTimeMillis()},"payload":{}}""")
            }
        }
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }
}
