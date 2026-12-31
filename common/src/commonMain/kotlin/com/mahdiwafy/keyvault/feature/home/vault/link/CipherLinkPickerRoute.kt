package com.mahdiwafy.keyvault.feature.home.vault.link

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.cipherlink.CipherLink
import com.mahdiwafy.keyvault.feature.navigation.DialogRouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter

data class CipherLinkPickerRoute(
    val args: Args,
) : DialogRouteForResult<CipherLinkPickerResult> {
    data class Args(
        val accountId: String,
        val excludedCipherId: String? = null,
    )

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<CipherLinkPickerResult>,
    ) {
        CipherLinkPickerScreen(
            args = args,
            transmitter = transmitter,
        )
    }
}

sealed interface CipherLinkPickerResult {
    data class Confirm(
        val link: CipherLink,
    ) : CipherLinkPickerResult

    data object Deny : CipherLinkPickerResult
}
