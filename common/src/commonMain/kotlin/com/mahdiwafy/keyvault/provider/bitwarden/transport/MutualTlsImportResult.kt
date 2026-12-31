package com.mahdiwafy.keyvault.provider.bitwarden.transport

import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv

sealed interface MutualTlsImportResult {
    data class Success(
        val imported: ServerEnv.MutualTls.ImportedPkcs12,
        val metadata: MutualTlsCertificateMetadata,
    ) : MutualTlsImportResult

    data object PasswordRequired : MutualTlsImportResult

    data object InvalidPassword : MutualTlsImportResult

    data object Error : MutualTlsImportResult
}
