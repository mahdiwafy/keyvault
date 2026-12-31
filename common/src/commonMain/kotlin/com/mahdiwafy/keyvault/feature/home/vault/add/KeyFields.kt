package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.model.GeneratedGpgKey
import com.mahdiwafy.keyvault.common.model.KeyPair
import com.mahdiwafy.keyvault.feature.gpgkey.userids.GpgUserIdsState
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import kotlinx.serialization.SerialName

@kotlinx.serialization.Serializable
data class SshKeyValue(
    @SerialName("privateKey")
    val privateKey: String,
    @SerialName("publicKey")
    val publicKey: String,
    @SerialName("fingerprint")
    val fingerprint: String,
)

data class SshKeyFieldState(
    val keyPair: SshKeyValue? = null,
    val onChange: (KeyPair) -> Unit,
    val onImport: () -> Unit,
)

data class GpgKeyFieldState(
    val gpgKey: GeneratedGpgKey? = null,
    val expiration: SupportingRow? = null,
    val identityManagement: SupportingRow? = null,
    val userIds: GpgUserIdsState? = null,
    val enabled: Boolean = true,
    val onChange: (GeneratedGpgKey) -> Unit,
    val onImport: () -> Unit,
) {
    data class SupportingRow(
        val value: String? = null,
        val text: String? = null,
        val onClick: (() -> Unit)? = null,
    )
}
