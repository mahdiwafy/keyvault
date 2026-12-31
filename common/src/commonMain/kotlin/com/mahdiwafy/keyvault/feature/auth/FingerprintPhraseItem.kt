package com.mahdiwafy.keyvault.feature.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Icon
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.feature.largetype.LargeTypeRoute
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.copy
import com.mahdiwafy.keyvault.res.fingerprint_phrase
import com.mahdiwafy.keyvault.res.fingerprint_phrase_help_title
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon

/**
 * Returns a Bitwarden fingerprint phrase as a value row, with the actions
 * to copy it, show it in large type and learn what it is. The ids of the
 * actions start with [actionIdPrefix].
 */
suspend fun RememberStateFlowScope.fingerprintPhraseItem(
    id: String,
    actionIdPrefix: String,
    fingerprint: String,
    copyText: CopyText,
): VaultViewItem.Value = VaultViewItem.Value(
    id = id,
    title = translate(Res.string.fingerprint_phrase),
    value = fingerprint,
    monospace = true,
    colorize = true,
    leading = {
        Icon(Icons.Outlined.Fingerprint, null)
    },
    dropdown = buildContextItems {
        section {
            this += copyText.FlatItemAction(
                id = "$actionIdPrefix.copy",
                title = Res.string.copy.wrap(),
                value = fingerprint,
            )
        }
        section {
            this += LargeTypeRoute.showInLargeTypeActionOrNull(
                translator = this@fingerprintPhraseItem,
                text = fingerprint,
                colorize = true,
                navigate = this@fingerprintPhraseItem::navigate,
            )
            this += LargeTypeRoute.showInLargeTypeActionAndLockOrNull(
                translator = this@fingerprintPhraseItem,
                text = fingerprint,
                colorize = true,
                navigate = this@fingerprintPhraseItem::navigate,
            )
        }
        section {
            this += FlatItemAction(
                id = "$actionIdPrefix.help",
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                title = Res.string.fingerprint_phrase_help_title.wrap(),
                trailing = {
                    ChevronIcon()
                },
                onClick = {
                    val url = "https://bitwarden.com/help/fingerprint-phrase/"
                    val intent = NavigationIntent.NavigateToBrowser(url)
                    navigate(intent)
                },
            )
        }
    },
)
