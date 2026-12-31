package app.smartlej.timer.link

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothStatusCodes
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.os.SystemClock
import java.util.UUID
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LinkState { BLUETOOTH_OFF, SEARCHING, CONNECTED }

enum class LinkChannel(internal val characteristic: UUID) {
    RESULTS(UUID.fromString("7b1d0002-5c3a-4e2b-9f6a-2d8c41e0b7a5")),
    LIVE(UUID.fromString("7b1d0004-5c3a-4e2b-9f6a-2d8c41e0b7a5")),
}

private val TIMER_SERVICE: UUID = UUID.fromString("7b1d0001-5c3a-4e2b-9f6a-2d8c41e0b7a5")
private val PLAYER_CHARACTERISTIC: UUID = UUID.fromString("7b1d0003-5c3a-4e2b-9f6a-2d8c41e0b7a5")
private val SUBSCRIPTION_DESCRIPTOR: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
private const val RESULTS_WAITING_FOR_COLLECTOR = 64
private const val LONGEST_WAIT_FOR_PLAYER_ANSWER_MS = 3000L
private const val PAUSE_BEFORE_NEXT_PLAYER_WRITE_MS = 500L

@SuppressLint("MissingPermission")
class SmartLejLink(
    private val context: Context,
    private val requiredChannel: LinkChannel,
    private val optionalChannel: LinkChannel? = null,
) {

    private val mainThread = Handler(Looper.getMainLooper())
    private val bluetoothAdapter = context.getSystemService(BluetoothManager::class.java).adapter
    private val linkState = MutableStateFlow(LinkState.SEARCHING)
    private val receivedResults = MutableSharedFlow<TimerResult>(extraBufferCapacity = RESULTS_WAITING_FOR_COLLECTOR)
    private val liveReading = MutableStateFlow<ReceivedReading?>(null)
    private val wantedPlayerIsOnDevice = MutableStateFlow(false)

    private var linkIsWanted = false
    private var scanIsRunning = false
    private var openGatt: BluetoothGatt? = null
    private var characteristicsToSubscribe = emptyList<BluetoothGattCharacteristic>()
    private var wantedPlayerName: String? = null
    private var playerNameOnDevice: String? = null
    private var playerNameInFlight: String? = null
    private val reconnectAfterUnansweredWrite = Runnable { openGatt?.disconnect() }
    private val writeWantedPlayerAgain = Runnable { writeWantedPlayerWhenPossible() }

    val state: StateFlow<LinkState> = linkState.asStateFlow()
    val results: SharedFlow<TimerResult> = receivedResults.asSharedFlow()
    val live: StateFlow<ReceivedReading?> = liveReading.asStateFlow()
    val deviceHasWantedPlayer: StateFlow<Boolean> = wantedPlayerIsOnDevice.asStateFlow()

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
        comparePlayerOnDeviceWithWanted()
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
        liveReading.value = null
        characteristicsToSubscribe = emptyList()
        mainThread.removeCallbacks(reconnectAfterUnansweredWrite)
        mainThread.removeCallbacks(writeWantedPlayerAgain)
        playerNameInFlight = null
        playerNameOnDevice = null
        comparePlayerOnDeviceWithWanted()
    }

    private fun comparePlayerOnDeviceWithWanted() {
        wantedPlayerIsOnDevice.value = playerNameOnDevice != null && playerNameOnDevice == wantedPlayerName
    }

    private fun searchAgainAfterLoss(lostGatt: BluetoothGatt) {
        lostGatt.close()
        forgetGatt()
        searchUnlessLinked()
    }

    private fun subscribeToChannels(gatt: BluetoothGatt) {
        val timerService = gatt.getService(TIMER_SERVICE)
        val offeredCharacteristics = listOfNotNull(requiredChannel, optionalChannel)
            .mapNotNull { timerService?.getCharacteristic(it.characteristic) }
        val requiredChannelIsOffered = offeredCharacteristics.any { it.uuid == requiredChannel.characteristic }
        if (!requiredChannelIsOffered) {
            gatt.disconnect()
            return
        }
        characteristicsToSubscribe = offeredCharacteristics
        subscribeToNextCharacteristic(gatt)
    }

    private fun subscribeToNextCharacteristic(gatt: BluetoothGatt) {
        val characteristic = characteristicsToSubscribe.firstOrNull()
        if (characteristic == null) {
            linkState.value = LinkState.CONNECTED
            writeWantedPlayerWhenPossible()
            return
        }
        characteristicsToSubscribe = characteristicsToSubscribe.drop(1)
        val subscription = characteristic.getDescriptor(SUBSCRIPTION_DESCRIPTOR)
        if (subscription == null) {
            gatt.disconnect()
            return
        }
        gatt.setCharacteristicNotification(characteristic, true)
        val requestStatus = gatt.writeDescriptor(subscription, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
        if (requestStatus != BluetoothStatusCodes.SUCCESS) {
            gatt.disconnect()
        }
    }

    private fun writeWantedPlayerWhenPossible() {
        val gatt = openGatt
        val nameBeingWritten = wantedPlayerName
        val linkIsReady = linkState.value == LinkState.CONNECTED
        val anotherWriteIsInFlight = playerNameInFlight != null
        val deviceShowsWantedPlayer = playerNameOnDevice == nameBeingWritten
        if (gatt == null || nameBeingWritten == null || !linkIsReady || anotherWriteIsInFlight || deviceShowsWantedPlayer) {
            return
        }
        val playerCharacteristic = gatt.getService(TIMER_SERVICE)?.getCharacteristic(PLAYER_CHARACTERISTIC) ?: return
        val requestStatus = gatt.writeCharacteristic(
            playerCharacteristic,
            nameBeingWritten.toByteArray(Charsets.UTF_8),
            BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT,
        )
        if (requestStatus == BluetoothStatusCodes.SUCCESS) {
            playerNameInFlight = nameBeingWritten
            mainThread.postDelayed(reconnectAfterUnansweredWrite, LONGEST_WAIT_FOR_PLAYER_ANSWER_MS)
        } else {
            writeWantedPlayerAfterPause()
        }
    }

    private fun writeWantedPlayerAfterPause() {
        mainThread.removeCallbacks(writeWantedPlayerAgain)
        mainThread.postDelayed(writeWantedPlayerAgain, PAUSE_BEFORE_NEXT_PLAYER_WRITE_MS)
    }

    private fun finishPlayerWrite(deviceTookName: Boolean) {
        mainThread.removeCallbacks(reconnectAfterUnansweredWrite)
        playerNameOnDevice = if (deviceTookName) playerNameInFlight else null
        playerNameInFlight = null
        comparePlayerOnDeviceWithWanted()
        if (deviceTookName) writeWantedPlayerWhenPossible() else writeWantedPlayerAfterPause()
    }

    private fun showReading(reading: LiveReading) {
        liveReading.value = ReceivedReading(reading, SystemClock.elapsedRealtime())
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
            subscribeToChannels(gatt)
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            val subscriptionWorked = status == BluetoothGatt.GATT_SUCCESS
            if (!subscriptionWorked) {
                gatt.disconnect()
                return
            }
            subscribeToNextCharacteristic(gatt)
        }

        override fun onCharacteristicWrite(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            finishPlayerWrite(deviceTookName = status == BluetoothGatt.GATT_SUCCESS)
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
            when (characteristic.uuid) {
                LinkChannel.RESULTS.characteristic -> timerResultOf(value)?.let(receivedResults::tryEmit)
                LinkChannel.LIVE.characteristic -> liveReadingOf(value)?.let(::showReading)
            }
        }
    }
}
