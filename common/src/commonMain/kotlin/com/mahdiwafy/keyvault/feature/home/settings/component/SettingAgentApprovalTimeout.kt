package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassEmpty
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_agent_approval_timeout_title
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.format
import kotlin.reflect.KClass
import kotlin.time.Duration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource

/**
 * The approval timeout is not configurable on Android, where the
 * Termux helpers give up on a request after a fixed time.
 */
internal val agentApprovalTimeoutPlatformClasses = listOf(Platform.Desktop::class)

/** How long an agent's approval prompt waits for the user, as the settings name it. */
suspend fun agentApprovalTimeoutTitle(
    duration: Duration,
    context: LeContext,
): String = duration.format(context)

/**
 * The picker of how long an agent's approval prompt waits for the user.
 *
 * @param actionIdPrefix Identifies each option as `<prefix>.<seconds>`.
 */
@Suppress("LongParameterList")
internal fun settingAgentApprovalTimeoutProvider(
    approvalTimeout: Flow<Duration>,
    approvalTimeoutVariants: Flow<List<Duration>>,
    putApprovalTimeout: (Duration) -> IO<Unit>,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
    platformClasses: List<KClass<out Platform>>,
    searchTokens: List<String>,
    actionIdPrefix: String,
): SettingComponent = combine(
    approvalTimeout,
    approvalTimeoutVariants,
) { current, variants ->
    val text = agentApprovalTimeoutTitle(current, context)
    val dropdown = variants
        .map { duration ->
            FlatItemAction(
                id = "$actionIdPrefix.${duration.inWholeSeconds}",
                title = TextHolder.Value(agentApprovalTimeoutTitle(duration, context)),
                selected = duration == current,
                onClick = {
                    putApprovalTimeout(duration)
                        .launchIn(windowCoroutineScope)
                },
            )
        }

    SettingIi(
        platformClasses = platformClasses,
        search = SettingIi.Search(
            group = "security",
            tokens = searchTokens,
        ),
    ) {
        LocalSettingPaneComponents.current.KgPicker(
            icon = Icons.Outlined.HourglassEmpty,
            title = stringResource(Res.string.pref_item_agent_approval_timeout_title),
            text = text,
            dropdown = dropdown,
        )
    }
}
