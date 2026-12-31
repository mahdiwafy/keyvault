package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.URL_PRIVACY_POLICY
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasBrowser
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultWebsite
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingPrivacyPolicyProvider(
    koinScope: Scope,
): SettingComponent = settingPrivacyPolicyProvider()

fun settingPrivacyPolicyProvider(): SettingComponent = kotlin.run {
    // Do not render the field if there's nothing
    // to show its full content in.
    if (!CurrentPlatform.hasBrowser()) {
        return@run flowOf(null)
    }

    val item = SettingIi(
        search = SettingIi.Search(
            group = "about",
            tokens = listOf(
                "privacy",
                "policy",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingPrivacyPolicy(
            onClick = {
                val intent = NavigationIntent.NavigateToBrowser(
                    url = URL_PRIVACY_POLICY,
                )
                navigationController.queue(intent)
            },
        )
    }
    flowOf(item)
}

@Composable
private fun SettingPrivacyPolicy(
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.PrivacyTip,
        subIcon = Icons.Outlined.KeyVaultWebsite,
        trailing = {
            ChevronIcon()
        },
        title = stringResource(Res.string.pref_item_privacy_policy_title),
        onClick = onClick,
    )
}
