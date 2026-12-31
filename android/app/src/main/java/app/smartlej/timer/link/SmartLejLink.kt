package app.smartlej.timer.link

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import app.smartlej.timer.domain.TimerResult
import app.smartlej.timer.domain.timerResultOf
import java.util.UUID
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LinkState { BLUETOOTH_OFF, SEARCHING, CONNECTED }

private val TIMER_SERVICE: UUID = UUID.fromString("7b1d0001-5c3a-4e2b-9f6a-2d8c41e0b7a5")
private val RESULT_CHARACTERISTIC: UUID = UUID.fromString("7b1d0002-5c3a-4e2b-9f6a-2d8c41e0b7a5")
private val PLAYER_CHARACTERISTIC: UUID = UUID.fromString("7b1d0003-5c3a-4e2b-9f6a-2d8c41e0b7a5")
private val SUBSCRIPTION_DESCRIPTOR: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
private const val RESULTS_WAITING_FOR_COLLECTOR = 64

@SuppressLint("MissingPermission")
class SmartLejLink(private val context: Context) {

    private val mainThread = Handler(Looper.getMainLooper())
    private val bluetoothAdapter = context.getSystemService(BluetoothManager::class.java).adapter
    private val linkState = MutableStateFlow(LinkState.SEARCHING)
    private val receivedResults = MutableSharedFlow<TimerResult>(extraBufferCapacity = RESULTS_WAITING_FOR_COLLECTOR)

    private var linkIsWanted = false
    private var scanIsRunning = false
    private var openGatt: BluetoothGatt? = null
    private var wantedPlayerName = ""
    private var playerNameOnDevice: String? = null
    private var playerWriteIsInFlight = false

    val state: StateFlow<LinkState> = linkState.asStateFlow()
    val results: SharedFlow<TimerResult> = receivedResults.asSharedFlow()

    fun start() {
        linkIsWanted = true
        searchUnlessLinked()
    }

    fun stop() {
        linkIsWanted = false
        stopScan()
        openGatt?.close()
        forgetGatt()
    }

    fun showPlayerOnDevice(payloadName: String) {
        wantedPlayerName = payloadName
        writeWantedPlayerWhenPossible()
    }

    private fun searchUnlessLinked() {
        val gattIsOpen = openGatt != null
        if (!linkIsWanted || scanIsRunning || gattIsOpen) {
            return
        }
        val scannerOfEnabledBluetooth = bluetoothAdapter.bluetoothLeScanner
        if (scannerOfEnabledBluetooth == null) {
            linkState.value = LinkState.BLUETOOTH_OFF
            return
        }
        linkState.value = LinkState.SEARCHING
        val onlyTimerService = ScanFilter.Builder().setServiceUuid(ParcelUuid(TIMER_SERVICE)).build()
        val fastScan = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
        scannerOfEnabledBluetooth.startScan(listOf(onlyTimerService), fastScan, scanCallback)
        scanIsRunning = true
    }

    private fun stopScan() {
        if (!scanIsRunning) {
            return
        }
        scanIsRunning = false
        bluetoothAdapter.bluetoothLeScanner?.stopScan(scanCallback)
    }

    private fun connectTo(device: BluetoothDevice) {
        stopScan()
        openGatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE, BluetoothDevice.PHY_LE_1M_MASK, mainThread)
    }

    private fun forgetGatt() {
        openGatt = null
        playerNameOnDevice = null
        playerWriteIsInFlight = false
    }

    private fun searchAgainAfterLoss(lostGatt: BluetoothGatt) {
        lostGatt.close()
        forgetGatt()
        searchUnlessLinked()
    }

    private fun subscribeToResults(gatt: BluetoothGatt) {
        val resultCharacteristic = gatt.getService(TIMER_SERVICE)?.getCharacteristic(RESULT_CHARACTERISTIC)
        val subscription = resultCharacteristic?.getDescriptor(SUBSCRIPTION_DESCRIPTOR)
        if (resultCharacteristic == null || subscription == null) {
            gatt.disconnect()
            return
        }
        gatt.setCharacteristicNotification(resultCharacteristic, true)
        gatt.writeDescriptor(subscription, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
    }

    private fun writeWantedPlayerWhenPossible() {
        val gatt = openGatt
        val linkIsReady = linkState.value == LinkState.CONNECTED
        val deviceShowsWantedPlayer = playerNameOnDevice == wantedPlayerName
        if (gatt == null || !linkIsReady || playerWriteIsInFlight || deviceShowsWantedPlayer) {
            return
        }
        val playerCharacteristic = gatt.getService(TIMER_SERVICE)?.getCharacteristic(PLAYER_CHARACTERISTIC) ?: return
        val nameBeingWritten = wantedPlayerName
        val writeStatus = gatt.writeCharacteristic(
            playerCharacteristic,
            nameBeingWritten.toByteArray(Charsets.UTF_8),
            BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT,
        )
        if (writeStatus == BluetoothGatt.GATT_SUCCESS) {
            playerWriteIsInFlight = true
            playerNameOnDevice = nameBeingWritten
        }
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            mainThread.post {
                if (scanIsRunning) {
                    connectTo(result.device)
                }
            }
        }

        override fun onScanFailed(errorCode: Int) {
            mainThread.post { scanIsRunning = false }
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            val gattIsCurrent = gatt === openGatt
            if (!gattIsCurrent) {
                return
            }
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> gatt.discoverServices()
                BluetoothProfile.STATE_DISCONNECTED -> searchAgainAfterLoss(gatt)
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            subscribeToResults(gatt)
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            val subscriptionWorked = status == BluetoothGatt.GATT_SUCCESS
            if (!subscriptionWorked) {
                gatt.disconnect()
                return
            }
            linkState.value = LinkState.CONNECTED
            writeWantedPlayerWhenPossible()
        }

        override fun onCharacteristicWrite(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            playerWriteIsInFlight = false
            val writeFailed = status != BluetoothGatt.GATT_SUCCESS
            if (writeFailed) {
                playerNameOnDevice = null
            }
            writeWantedPlayerWhenPossible()
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
            val valueIsResult = characteristic.uuid == RESULT_CHARACTERISTIC
            if (valueIsResult) {
                timerResultOf(value)?.let(receivedResults::tryEmit)
            }
        }
    }
}
