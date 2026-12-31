package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetClipboardAutoClear
import com.mahdiwafy.keyvault.common.usecase.GetClipboardAutoClearVariants
import com.mahdiwafy.keyvault.common.usecase.PutClipboardAutoClear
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
import com.mahdiwafy.keyvault.ui.format
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlin.time.Duration
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingClipboardAutoClearProvider(
    koinScope: Scope,
) = settingClipboardAutoClearProvider(
    getClipboardAutoClear = koinScope.get(),
    getClipboardAutoClearVariants = koinScope.get(),
    putClipboardAutoClear = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingClipboardAutoClearProvider(
    getClipboardAutoClear: GetClipboardAutoClear,
    getClipboardAutoClearVariants: GetClipboardAutoClearVariants,
    putClipboardAutoClear: PutClipboardAutoClear,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getClipboardAutoClear(),
    getClipboardAutoClearVariants(),
) { timeout, variants ->
    if (CurrentPlatform.hasWatch()) {
        return@combine null
    }

    val text = getAutoClearDurationTitle(timeout, context)
    val dropdown = variants
        .map { duration ->
            val actionSelected = timeout == duration
            val actionTitle = getAutoClearDurationTitle(duration, context)
            FlatItemAction(
                id = "settings.clipboardAutoClear.${duration.inWholeSeconds}",
                title = TextHolder.Value(actionTitle),
                selected = actionSelected,
                onClick = {
                    putClipboardAutoClear(duration)
                        .launchIn(windowCoroutineScope)
                },
            )
        }

    SettingIi(
        platformClasses = listOf(
            Platform.Mobile::class,
            Platform.Desktop::class,
        ),
    ) {
        SettingClipboardAutoClear(
            text = text,
            dropdown = dropdown,
        )
    }
}

private suspend fun getAutoClearDurationTitle(duration: Duration, context: LeContext) = when (duration) {
    Duration.ZERO -> textResource(
        Res.string.pref_item_clipboard_auto_clear_immediately_text,
        context,
    )

    Duration.INFINITE -> textResource(
        Res.string.pref_item_clipboard_auto_clear_never_text,
        context,
    )

    else -> duration.format(context)
}

@Composable
private fun SettingClipboardAutoClear(
    text: String,
    dropdown: List<FlatItemAction>,
) {
    LocalSettingPaneComponents.current.KgPicker(
        icon = Icons.Outlined.ContentPaste,
        subIcon = Icons.Outlined.Timer,
        title = stringResource(Res.string.pref_item_clipboard_auto_clear_title),
        text = text,
        dropdown = dropdown,
    )
}
