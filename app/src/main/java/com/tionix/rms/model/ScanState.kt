package com.tionix.rms.model

enum class ScanStep {
    USER_SELECTION,
    LOCATION_SCAN,
    BOX_SCAN,
    FILE_SCAN,
    CLIENT_SELECTION,
    OLD_BOX_SCAN,
    NEW_BOX_SCAN
}

enum class WorkflowType {
    FRESH_BOX_TO_LOCATION,       // Workflow 1
    PICKUP_INVENTORY,            // Workflow 2
    REFILE_INTO_PARENT,          // Workflow 3
    SEGREGATION_CULLING          // Workflow 4
}

data class ScanSession(
    val type: WorkflowType,
    val steps: List<ScanStep>,
    val currentStepIndex: Int = 0,
    val scannedData: MutableMap<ScanStep, MutableList<String>> = mutableMapOf()
)
