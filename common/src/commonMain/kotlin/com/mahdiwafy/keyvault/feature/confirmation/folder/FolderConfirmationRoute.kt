package com.mahdiwafy.keyvault.feature.confirmation.folder

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.DialogRouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter

class FolderConfirmationRoute(
    val args: Args,
) : DialogRouteForResult<FolderConfirmationResult> {
    data class Args(
        val accountId: AccountId,
        val blacklistedFolderIds: Set<String?> = emptySet(),
    )

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<FolderConfirmationResult>,
    ) {
        FolderConfirmationScreen(
            args = args,
            transmitter = transmitter,
        )
    }
}
