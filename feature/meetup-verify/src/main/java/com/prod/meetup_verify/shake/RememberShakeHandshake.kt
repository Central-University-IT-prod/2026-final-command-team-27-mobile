package com.prod.meetup_verify.shake

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

data class ShakeHandshakeState(
    val state: HandshakeState = HandshakeState.IDLE,
    val peerId: String? = null
)

@Composable
fun rememberShakeHandshake(
    matchId: String,
    enabled: Boolean = true,
    onConfirmed: (peerId: String) -> Unit = {}
): ShakeHandshakeState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var handshakeState by remember { mutableStateOf(ShakeHandshakeState()) }

    val controller = remember(matchId) {
        ShakeHandshakeController(
            context = context,
            matchId = matchId,
            onStateChanged = { newState ->
                handshakeState = handshakeState.copy(state = newState)
            },
            onHandshakeConfirmed = { peerId ->
                handshakeState = handshakeState.copy(
                    state = HandshakeState.CONFIRMED,
                    peerId = peerId
                )
                onConfirmed(peerId)
            }
        )
    }

    DisposableEffect(lifecycleOwner, enabled) {
        if (!enabled) {
            return@DisposableEffect onDispose { }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> controller.start()
                Lifecycle.Event.ON_PAUSE -> controller.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            controller.start()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.stop()
        }
    }

    return handshakeState
}
