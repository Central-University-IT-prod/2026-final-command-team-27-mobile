package com.prod.meetup_verify.shake

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.prod.designkit.tokens.ComponentDefaults

enum class HandshakeState {
    IDLE,
    SHAKING,
    SEARCHING,
    CONFIRMED
}

class ShakeHandshakeController(
    private val context: Context,
    private val matchId: String,
    private val onStateChanged: (HandshakeState) -> Unit,
    private val onHandshakeConfirmed: (peerId: String) -> Unit
) {

    private val handler = Handler(Looper.getMainLooper())
    private var confirmed = false

    private val stopAdvertisingRunnable: Runnable = Runnable {
        bleManager.stop()
    }

    private var shakeDetector: ShakeDetector
    private var bleManager: BleHandshakeManager

    private val shakeCheckRunnable: Runnable = object : Runnable {
        override fun run() {
            val elapsed = shakeDetector.elapsedMs()
            if (elapsed >= ComponentDefaults.ShakeHandshake.shakeDurationMs) {
                onStateChanged(HandshakeState.SEARCHING)
                bleManager.start(context, matchId)
                scheduleBleTimeout()
            } else {
                handler.postDelayed(this, 100)
            }
        }
    }

    private val bleTimeoutRunnable: Runnable = Runnable {
        if (!confirmed) {
            bleManager.stop()
            onStateChanged(HandshakeState.IDLE)
        }
    }

    init {
        shakeDetector = ShakeDetector { isShaking ->
            handler.post {
                if (isShaking) {
                    confirmed = false
                    onStateChanged(HandshakeState.SHAKING)
                    handler.post(shakeCheckRunnable)
                } else {
                    handler.removeCallbacks(shakeCheckRunnable)
                    if (!confirmed) {
                        bleManager.stop()
                        handler.removeCallbacks(bleTimeoutRunnable)
                        onStateChanged(HandshakeState.IDLE)
                    }
                }
            }
        }

        bleManager = BleHandshakeManager { peerId ->
            handler.post {
                if (!confirmed) {
                    confirmed = true
                    handler.removeCallbacks(bleTimeoutRunnable)
                    handler.removeCallbacks(shakeCheckRunnable)
                    bleManager.stopScanOnly()
                    handler.postDelayed(stopAdvertisingRunnable, KEEP_ADVERTISING_MS)
                    onStateChanged(HandshakeState.CONFIRMED)
                    onHandshakeConfirmed(peerId)
                }
            }
        }
    }

    fun start() {
        confirmed = false
        onStateChanged(HandshakeState.IDLE)
        shakeDetector.start(context)
    }

    fun stop() {
        handler.removeCallbacks(bleTimeoutRunnable)
        handler.removeCallbacks(shakeCheckRunnable)
        handler.removeCallbacks(stopAdvertisingRunnable)
        shakeDetector.stop()
        bleManager.stop()
        confirmed = false
    }

    companion object {
        private const val KEEP_ADVERTISING_MS = 3000L
    }

    private fun scheduleBleTimeout() {
        handler.removeCallbacks(bleTimeoutRunnable)
        handler.postDelayed(
            bleTimeoutRunnable,
            ComponentDefaults.ShakeHandshake.bleScanTimeoutMs
        )
    }
}
