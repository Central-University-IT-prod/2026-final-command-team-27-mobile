package com.prod.meetup_verify.shake

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.ParcelUuid
import android.util.Log
import java.util.UUID

@SuppressLint("MissingPermission")
class BleHandshakeManager(
    private val onPeerFound: (peerId: String) -> Unit
) {

    private var advertiser: BluetoothLeAdvertiser? = null
    private var scanner: BluetoothLeScanner? = null
    private var isAdvertising = false
    private var isScanning = false

    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
            isAdvertising = true
        }

        override fun onStartFailure(errorCode: Int) {
            isAdvertising = false
            Log.w(TAG, "Advertise failed: $errorCode")
        }
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            try {
                val address = result.device?.address ?: return
                onPeerFound(address)
            } catch (e: SecurityException) {
                Log.w(TAG, "Permission denied in onScanResult", e)
            } catch (e: Exception) {
                Log.w(TAG, "Error in onScanResult", e)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            isScanning = false
            Log.w(TAG, "Scan failed: $errorCode")
        }
    }

    private var serviceUuid: UUID = SERVICE_UUID

    fun start(context: Context, matchId: String) {
        try {
            serviceUuid = UUID.nameUUIDFromBytes(
                ("t-match-handshake-$matchId").toByteArray()
            )

            val bluetoothManager =
                context.getSystemService(Context.BLUETOOTH_SERVICE)
                        as? BluetoothManager ?: return
            val adapter = bluetoothManager.adapter ?: return
            if (!adapter.isEnabled) return

            advertiser = adapter.bluetoothLeAdvertiser
            scanner = adapter.bluetoothLeScanner

            startAdvertising()
            startScanning()
        } catch (e: Exception) {
            Log.e(TAG, "BLE start failed", e)
        }
    }

    fun stopScanOnly() {
        stopScanning()
    }

    fun stop() {
        stopAdvertising()
        stopScanning()
        advertiser = null
        scanner = null
    }

    private fun startAdvertising() {
        try {
            val adv = advertiser ?: return

            val settings = AdvertiseSettings.Builder()
                .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
                .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
                .setConnectable(false)
                .setTimeout(0)
                .build()

            val data = AdvertiseData.Builder()
                .addServiceUuid(ParcelUuid(serviceUuid))
                .setIncludeDeviceName(false)
                .setIncludeTxPowerLevel(false)
                .build()

            adv.startAdvertising(settings, data, advertiseCallback)
        } catch (e: Exception) {
            Log.e(TAG, "startAdvertising failed", e)
        }
    }

    private fun startScanning() {
        try {
            val sc = scanner ?: return

            val filter = ScanFilter.Builder()
                .setServiceUuid(ParcelUuid(serviceUuid))
                .build()

            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .setReportDelay(0)
                .build()

            sc.startScan(listOf(filter), settings, scanCallback)
            isScanning = true
        } catch (e: Exception) {
            Log.e(TAG, "startScanning failed", e)
        }
    }

    private fun stopAdvertising() {
        try {
            if (isAdvertising) {
                advertiser?.stopAdvertising(advertiseCallback)
                isAdvertising = false
            }
        } catch (e: Exception) {
            isAdvertising = false
            Log.e(TAG, "stopAdvertising failed", e)
        }
    }

    private fun stopScanning() {
        try {
            if (isScanning) {
                scanner?.stopScan(scanCallback)
                isScanning = false
            }
        } catch (e: Exception) {
            isScanning = false
            Log.e(TAG, "stopScanning failed", e)
        }
    }

    companion object {
        private const val TAG = "BleHandshake"
        val SERVICE_UUID: UUID =
            UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    }
}
