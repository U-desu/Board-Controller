package com.udesu.boardcontroller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.udesu.boardcontroller.remote.ConnectionState
import com.udesu.boardcontroller.remote.RemoteViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: RemoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                RemoteScreen(viewModel)
            }
        }
    }
}

@Composable
private fun RemoteScreen(viewModel: RemoteViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var endpointInput by remember(uiState.endpoint) { mutableStateOf(uiState.endpoint) }
    val screenWidthPx = with(LocalDensity.current) { 360.dp.toPx() }

    LaunchedEffect(Unit) {
        viewModel.start()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Connection: ${uiState.connectionState.name}",
            color = when (uiState.connectionState) {
                ConnectionState.CONNECTED -> Color(0xFF2E7D32)
                ConnectionState.CONNECTING -> Color(0xFFF9A825)
                ConnectionState.DISCONNECTED -> Color(0xFFC62828)
            }
        )
        Text(text = uiState.latestInfo)

        OutlinedTextField(
            value = endpointInput,
            onValueChange = { endpointInput = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("WebSocket endpoint") }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.updateEndpoint(endpointInput) }) {
                Text("Save & Reconnect")
            }
            Button(onClick = { viewModel.reconnect() }) {
                Text("Reconnect")
            }
        }

        SwipeArea(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            widthPx = screenWidthPx,
            onSwipe = viewModel::onSwipe
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = viewModel::sendPrev,
                modifier = Modifier.weight(1f)
            ) {
                Text("Prev")
            }
            Button(
                onClick = viewModel::sendNext,
                modifier = Modifier.weight(1f)
            ) {
                Text("Next")
            }
        }
    }
}

@Composable
private fun SwipeArea(
    modifier: Modifier,
    widthPx: Float,
    onSwipe: (deltaX: Float, deltaY: Float, widthPx: Float) -> Unit
) {
    var totalX by remember { mutableFloatStateOf(0f) }
    var totalY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .height(260.dp)
            .background(Color(0xFFE3F2FD))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        onSwipe(totalX, totalY, widthPx)
                        totalX = 0f
                        totalY = 0f
                    },
                    onDragCancel = {
                        totalX = 0f
                        totalY = 0f
                    }
                ) { _, dragAmount ->
                    totalX += dragAmount.x
                    totalY += dragAmount.y
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Swipe area\nLeft swipe: Next\nRight swipe: Prev",
            textAlign = TextAlign.Center
        )
    }
}
