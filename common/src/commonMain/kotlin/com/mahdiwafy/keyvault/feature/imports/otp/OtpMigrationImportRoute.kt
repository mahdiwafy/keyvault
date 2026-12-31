package com.mahdiwafy.keyvault.feature.imports.otp

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.qr.VaultQrScan

/**
 * Imports the accounts of Google Authenticator export QR codes: each
 * becomes a new login of the account, or is added to an existing login.
 *
 * The scanned accounts live only as long as the screen; they are never
 * written anywhere but the vault.
 */
class OtpMigrationImportRoute(
    val args: Args,
) : Route {
    data class Args(
        /**
         * The account the new items are created in.
         */
        val accountId: AccountId,
        val initialScan: VaultQrScan? = null,
    )

    @Composable
    override fun Content() {
        OtpMigrationImportScreen(
            args = args,
        )
    }
}
