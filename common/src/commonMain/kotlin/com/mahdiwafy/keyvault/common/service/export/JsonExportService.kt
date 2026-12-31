package com.mahdiwafy.keyvault.common.service.export

import com.mahdiwafy.keyvault.common.model.DCollection
import com.mahdiwafy.keyvault.common.model.DFolder
import com.mahdiwafy.keyvault.common.model.DOrganization
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.service.export.model.JsonExportTarget

interface JsonExportService {
    /**
     * Exports given content into an extended Bitwarden
     * JSON export format.
     */
    fun export(
        organizations: List<DOrganization>,
        collections: List<DCollection>,
        folders: List<DFolder>,
        ciphers: List<DSecret>,
        target: JsonExportTarget = JsonExportTarget.KeyVault,
    ): String
}
