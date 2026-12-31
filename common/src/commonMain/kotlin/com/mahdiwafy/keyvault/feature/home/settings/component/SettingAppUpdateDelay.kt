package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdateDelay
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdateDelayVariants
import com.mahdiwafy.keyvault.common.usecase.PutAppUpdateDelay
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.format
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope
import kotlin.time.Duration

fun settingAppUpdateDelayProvider(
    koinScope: Scope,
) = settingAppUpdateDelayProvider(
    getAppUpdateDelay = koinScope.get(),
    getAppUpdateDelayVariants = koinScope.get(),
    putAppUpdateDelay = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingAppUpdateDelayProvider(
    getAppUpdateDelay: GetAppUpdateDelay,
    getAppUpdateDelayVariants: GetAppUpdateDelayVariants,
    putAppUpdateDelay: PutAppUpdateDelay,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getAppUpdateDelay(),
    getAppUpdateDelayVariants(),
) { delay, variants ->
    val text = formatAppUpdateDelay(delay, context)
    val dropdown = variants.map { duration ->
        val actionTitle = formatAppUpdateDelay(duration, context)
        FlatItemAction(
            id = "settings.appUpdateDelay.${duration.inWholeSeconds}",
            title = TextHolder.Value(actionTitle),
            selected = duration == delay,
            onClick = {
                putAppUpdateDelay(duration)
                    .launchIn(windowCoroutineScope)
            },
        )
    }

    SettingIi(
        search = SettingIi.Search(
            group = "about",
            tokens = listOf("app", "update", "release", "version", "new", "delay", "wait"),
        ),
    ) {
        LocalSettingPaneComponents.current.KgPicker(
            title = stringResource(Res.string.pref_item_app_update_delay_title),
            text = text,
            dropdown = dropdown,
        )
    }
}

/**
 * Formats the delay of an update notification:
 * "Immediately" for zero, the duration otherwise.
 */
suspend fun formatAppUpdateDelay(
    duration: Duration,
    context: LeContext,
): String = if (duration == Duration.ZERO) {
    textResource(Res.string.pref_item_app_update_delay_immediately_text, context)
} else {
    duration.format(context)
}
