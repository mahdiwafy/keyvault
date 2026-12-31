package com.mahdiwafy.keyvault.feature.applink

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesInfoSection
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_how_pair_text
import com.mahdiwafy.keyvault.res.app_link_how_pair_title
import com.mahdiwafy.keyvault.res.app_link_how_privacy_text
import com.mahdiwafy.keyvault.res.app_link_how_privacy_title
import com.mahdiwafy.keyvault.res.app_link_how_security_text
import com.mahdiwafy.keyvault.res.app_link_how_security_title
import com.mahdiwafy.keyvault.res.app_link_how_sync_text
import com.mahdiwafy.keyvault.res.app_link_how_sync_title
import org.jetbrains.compose.resources.StringResource

/** How linked devices work, a title and a text each. */
private val appLinkHowItWorks: List<Pair<StringResource, StringResource>>
    get() = listOf(
        Res.string.app_link_how_pair_title to Res.string.app_link_how_pair_text,
        Res.string.app_link_how_sync_title to Res.string.app_link_how_sync_text,
        Res.string.app_link_how_privacy_title to Res.string.app_link_how_privacy_text,
        Res.string.app_link_how_security_title to Res.string.app_link_how_security_text,
    )

/** How linked devices work, as the info notes of the backups and feedback screens. */
@Composable
internal fun AppLinkHowItWorks() {
    KeyVaultDevicesInfoSection(
        notes = appLinkHowItWorks,
    )
}
