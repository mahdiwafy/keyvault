package com.mahdiwafy.keyvault.feature.home.settings.accounts.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.FilePresent
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.isPortable
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.ic_logo_bitwarden
import com.mahdiwafy.keyvault.res.ic_keyvault
import com.mahdiwafy.keyvault.res.ic_logo_keepass
import org.jetbrains.compose.resources.DrawableResource

enum class AccountType(
    val fullName: String,
    val beta: Boolean = false,
    val local: Boolean = false,
    val capabilities: ProviderCapabilities,
    val logoImageRes: DrawableResource,
    val iconImageVector: ImageVector,
) {
    BITWARDEN(
        fullName = "Bitwarden",
        capabilities = ProviderCapabilities(
            supportsSends = true,
        ),
        logoImageRes = Res.drawable.ic_logo_bitwarden,
        iconImageVector = Icons.Outlined.Cloud,
    ),
    KEEPASS(
        fullName = "KeePass",
        beta = true,
        local = true,
        capabilities = ProviderCapabilities(
            supportsSends = false,
        ),
        logoImageRes = Res.drawable.ic_logo_keepass,
        iconImageVector = Icons.Outlined.FilePresent,
    ),
    NATIVE(
        fullName = "KeyVault",
        beta = true,
        local = true,
        capabilities = ProviderCapabilities(
            supportsSends = false,
        ),
        logoImageRes = Res.drawable.ic_keyvault,
        iconImageVector = Icons.Outlined.Devices,
    ),
}

/**
 * Account types available to [addableAccountOptions] and the account screen.
 *
 * KeyVault is a Bitwarden/Vaultwarden client: the only account a user can add
 * is a Bitwarden account (Bitwarden cloud or a self-hosted Vaultwarden
 * server). The KeePass and native providers still exist in the code for
 * accounts added by older versions, but they are no longer offered.
 */
@Suppress("UNUSED_PARAMETER")
fun addableAccountTypes(
    platform: Platform = CurrentPlatform,
    portable: Boolean = isPortable,
): List<AccountType> = listOf(AccountType.BITWARDEN)

data class ProviderCapabilities(
    val supportsSends: Boolean,
)
