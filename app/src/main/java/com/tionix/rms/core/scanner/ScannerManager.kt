package com.tionix.rms.core.scanner

import kotlinx.coroutines.flow.StateFlow

sealed interface ScannerEvent {
    data class BarcodeDetected(val barcode: String) : ScannerEvent
    data object ScannerConnected : ScannerEvent
    data object ScannerDisconnected : ScannerEvent
    data class ScannerError(val message: String) : ScannerEvent
}

interface ScannerManager {
    val scannerEvents: StateFlow<ScannerEvent?>
    fun startScanner()
    fun stopScanner()
    fun pauseScanner()
    fun resumeScanner()
    fun setContinuousScan(enabled: Boolean)
    fun simulateScan(barcode: String) // Helper for debug simulation
}
