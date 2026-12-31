package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetClipboardAutoRefresh
import com.mahdiwafy.keyvault.common.usecase.GetClipboardAutoRefreshVariants
import com.mahdiwafy.keyvault.common.usecase.PutClipboardAutoRefresh
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatDropdown
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.format
import com.mahdiwafy.keyvault.ui.icons.KeyVaultTwoFa
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlin.time.Duration
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingClipboardAutoRefreshProvider(
    koinScope: Scope,
) = settingClipboardAutoRefreshProvider(
    getClipboardAutoRefresh = koinScope.get(),
    getClipboardAutoRefreshVariants = koinScope.get(),
    putClipboardAutoRefresh = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingClipboardAutoRefreshProvider(
    getClipboardAutoRefresh: GetClipboardAutoRefresh,
    getClipboardAutoRefreshVariants: GetClipboardAutoRefreshVariants,
    putClipboardAutoRefresh: PutClipboardAutoRefresh,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getClipboardAutoRefresh(),
    getClipboardAutoRefreshVariants(),
) { timeout, variants ->
    if (CurrentPlatform.hasWatch()) {
        return@combine null
    }

    val text = getAutoRefreshDurationTitle(timeout, context)
    val dropdown = variants
        .map { duration ->
            val actionSelected = timeout == duration
            val actionTitle = getAutoRefreshDurationTitle(duration, context)
            FlatItemAction(
                id = "settings.clipboardAutoRefresh.${duration.inWholeSeconds}",
                title = TextHolder.Value(actionTitle),
                selected = actionSelected,
                onClick = {
                    putClipboardAutoRefresh(duration)
                        .launchIn(windowCoroutineScope)
                },
            )
        }

    SettingIi(
        platformClasses = listOf(
            Platform.Mobile::class,
        ),
    ) {
        SettingClipboardAutoRefresh(
            text = text,
            dropdown = dropdown,
        )
    }
}

private suspend fun getAutoRefreshDurationTitle(duration: Duration, context: LeContext) = when (duration) {
    Duration.ZERO -> textResource(
        Res.string.pref_item_clipboard_auto_refresh_otp_duration_never_text,
        context,
    )

    else -> duration.format(context)
}

@Composable
private fun SettingClipboardAutoRefresh(
    text: String,
    dropdown: List<FlatItemAction>,
) {
    val title = stringResource(Res.string.pref_item_clipboard_auto_refresh_otp_duration_title)
    LocalSettingPaneComponents.current.KgPicker(
        icon = Icons.Outlined.KeyVaultTwoFa,
        subIcon = Icons.Outlined.Notifications,
        title = {
            Text(
                text = title,
            )
        },
        titleText = title,
        text = {
            Column {
                Text(text)
                Spacer(
                    modifier = Modifier
                        .height(8.dp),
                )
                Text(
                    color = LocalContentColor.current
                        .combineAlpha(MediumEmphasisAlpha),
                    style = MaterialTheme.typography.bodySmall,
                    text = stringResource(Res.string.pref_item_clipboard_auto_refresh_otp_duration_note),
                )
            }
        },
        dropdown = dropdown,
    )
}
