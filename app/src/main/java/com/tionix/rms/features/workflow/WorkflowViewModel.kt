package com.tionix.rms.features.workflow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tionix.rms.core.common.UiState
import com.tionix.rms.core.database.ScanLogDao
import com.tionix.rms.core.database.ScanLogEntity
import com.tionix.rms.core.scanner.ScannerEvent
import com.tionix.rms.core.scanner.ScannerManager
import com.tionix.rms.model.ScanStep
import com.tionix.rms.model.WorkflowType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkflowViewModel @Inject constructor(
    private val scannerManager: ScannerManager,
    private val scanLogDao: ScanLogDao
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Map<ScanStep, List<String>>>>(UiState.Empty)
    val uiState: StateFlow<UiState<Map<ScanStep, List<String>>>> = _uiState.asStateFlow()

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    private val _scannerConnected = MutableStateFlow(true)
    val scannerConnected: StateFlow<Boolean> = _scannerConnected.asStateFlow()

    private val scannedData = mutableMapOf<ScanStep, MutableList<String>>()

    private var activeConfig: WorkflowConfig? = null

    init {
        // Observe scanner events
        viewModelScope.launch {
            scannerManager.scannerEvents.collect { event ->
                when (event) {
                    is ScannerEvent.BarcodeDetected -> {
                        processBarcode(event.barcode)
                    }
                    is ScannerEvent.ScannerConnected -> {
                        _scannerConnected.value = true
                    }
                    is ScannerEvent.ScannerDisconnected -> {
                        _scannerConnected.value = false
                    }
                    is ScannerEvent.ScannerError -> {
                        // Handle error
                    }
                    null -> {}
                }
            }
        }
    }

    fun setWorkflowType(type: WorkflowType) {
        val config = WorkflowRegistry.configs[type] ?: return
        activeConfig = config
        _currentStepIndex.value = 0
        scannedData.clear()
        config.steps.forEach { step ->
            scannedData[step] = mutableListOf()
        }
        _uiState.value = UiState.Success(scannedData.mapValues { it.value.toList() })
    }

    fun processBarcode(barcode: String): Boolean {
        val config = activeConfig ?: return false
        val currentStep = config.steps.getOrNull(_currentStepIndex.value) ?: return false

        if (barcode.isBlank()) return false

        val currentList = scannedData[currentStep] ?: mutableListOf()

        // 1. Duplicate detection
        if (currentList.contains(barcode)) {
            return false
        }

        // 2. Limit validations
        if (currentStep == ScanStep.BOX_SCAN && currentList.size >= config.maxBoxesLimit) {
            return false
        }

        currentList.add(barcode)
        scannedData[currentStep] = currentList
        _uiState.value = UiState.Success(scannedData.mapValues { it.value.toList() })
        return true
    }

    fun simulateScan(barcode: String): Boolean {
        return processBarcode(barcode)
    }

    fun advanceStep(onComplete: () -> Unit) {
        val config = activeConfig ?: return
        if (_currentStepIndex.value < config.steps.size - 1) {
            _currentStepIndex.value += 1
        } else {
            submitWorkflow(onComplete)
        }
    }

    private fun submitWorkflow(onComplete: () -> Unit) {
        val config = activeConfig ?: return
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            // Save to offline room DB
            scannedData.forEach { (step, list) ->
                list.forEach { barcode ->
                    scanLogDao.insertScanLog(
                        ScanLogEntity(
                            workflowType = config.type.name,
                            stepName = step.name,
                            barcode = barcode,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            }
            _uiState.value = UiState.Success(scannedData.mapValues { it.value.toList() })
            onComplete()
        }
    }
}
