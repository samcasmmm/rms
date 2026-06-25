package com.tionix.rms.features.workflow

import com.tionix.rms.model.ScanStep
import com.tionix.rms.model.WorkflowType

data class WorkflowConfig(
    val type: WorkflowType,
    val title: String,
    val description: String,
    val steps: List<ScanStep>,
    val maxBoxesLimit: Int = 9,
    val successMessage: String = "Workflow completed successfully!"
)

object WorkflowRegistry {
    val configs = mapOf(
        WorkflowType.FRESH_BOX_TO_LOCATION to WorkflowConfig(
            type = WorkflowType.FRESH_BOX_TO_LOCATION,
            title = "Fresh Box to Location",
            description = "Scan location and assign up to 9 new boxes.",
            steps = listOf(ScanStep.LOCATION_SCAN, ScanStep.BOX_SCAN),
            maxBoxesLimit = 9,
            successMessage = "Boxes allocated to location successfully."
        ),
        WorkflowType.PICKUP_INVENTORY to WorkflowConfig(
            type = WorkflowType.PICKUP_INVENTORY,
            title = "Pickup Inventory",
            description = "Select client, scan target parent box and files.",
            steps = listOf(ScanStep.CLIENT_SELECTION, ScanStep.BOX_SCAN, ScanStep.FILE_SCAN),
            maxBoxesLimit = Int.MAX_VALUE,
            successMessage = "Inventory pickup verified successfully."
        ),
        WorkflowType.REFILE_INTO_PARENT to WorkflowConfig(
            type = WorkflowType.REFILE_INTO_PARENT,
            title = "Refile Into Parent",
            description = "Refile individual files back into designated parents.",
            steps = listOf(ScanStep.FILE_SCAN, ScanStep.LOCATION_SCAN, ScanStep.BOX_SCAN),
            maxBoxesLimit = Int.MAX_VALUE,
            successMessage = "File refile verified."
        ),
        WorkflowType.SEGREGATION_CULLING to WorkflowConfig(
            type = WorkflowType.SEGREGATION_CULLING,
            title = "Segregation / Culling / Merging",
            description = "Transfer files from old parent box to new target box.",
            steps = listOf(ScanStep.OLD_BOX_SCAN, ScanStep.FILE_SCAN, ScanStep.NEW_BOX_SCAN),
            maxBoxesLimit = Int.MAX_VALUE,
            successMessage = "Culling and file migration completed."
        )
    )
}
