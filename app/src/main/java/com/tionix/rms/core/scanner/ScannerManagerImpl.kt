package com.tionix.rms.core.scanner

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScannerManagerImpl @Inject constructor() : ScannerManager {
    private val _scannerEvents = MutableStateFlow<ScannerEvent?>(null)
    override val scannerEvents: StateFlow<ScannerEvent?> = _scannerEvents.asStateFlow()

    private var isContinuous = false

    init {
        // Initially show connected for testing purposes
        _scannerEvents.value = ScannerEvent.ScannerConnected
    }

    override fun startScanner() {
        _scannerEvents.value = ScannerEvent.ScannerConnected
    }

    override fun stopScanner() {
        _scannerEvents.value = ScannerEvent.ScannerDisconnected
    }

    override fun pauseScanner() {
        // Paused state
    }

    override fun resumeScanner() {
        _scannerEvents.value = ScannerEvent.ScannerConnected
    }

    override fun setContinuousScan(enabled: Boolean) {
        isContinuous = enabled
    }

    override fun simulateScan(barcode: String) {
        _scannerEvents.value = ScannerEvent.BarcodeDetected(barcode)
    }
}
