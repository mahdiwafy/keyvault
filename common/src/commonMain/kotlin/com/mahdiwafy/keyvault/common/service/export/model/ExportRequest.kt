package com.mahdiwafy.keyvault.common.service.export.model

import com.mahdiwafy.keyvault.common.model.DFilter

data class ExportRequest(
    val filter: DFilter,
    val password: String,
    val attachments: Boolean,
    val format: ExportFormat = ExportFormat.Zip,
    val jsonTarget: JsonExportTarget = JsonExportTarget.KeyVault,
)
