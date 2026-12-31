package com.mahdiwafy.keyvault.feature.send.action

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Share
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.feature.send.add.SendAddRoute
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.hasShareFeature
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.icons.iconSmall

suspend fun createSendActionOrNull(
    translator: TranslatorScope,
    name: String = "",
    text: String,
    navigate: (NavigationIntent) -> Unit,
) = createSendAction(
    translator = translator,
    name = name,
    text = text,
    navigate = navigate,
)

suspend fun createSendAction(
    translator: TranslatorScope,
    name: String,
    text: String,
    navigate: (NavigationIntent) -> Unit,
) = FlatItemAction(
    id = "largeType.send",
    leading = iconSmall(Icons.AutoMirrored.Outlined.Send, Icons.Outlined.Add),
    title = Res.string.text_action_send_title.wrap(),
    onClick = {
        val args = SendAddRoute.Args(
            type = DSend.Type.Text,
            name = name,
            text = text,
        )
        val route = SendAddRoute(args)
        val intent = NavigationIntent.NavigateToRoute(route)
        navigate(intent)
    },
)

suspend fun createShareAction(
    translator: TranslatorScope,
    text: String,
    navigate: (NavigationIntent) -> Unit,
): FlatItemAction? = if (CurrentPlatform.hasShareFeature()) {
    FlatItemAction(
        id = "largeType.share",
        leading = icon(Icons.Outlined.Share),
        trailing = {
            ChevronIcon()
        },
        title = Res.string.text_action_share_with_title.wrap(),
        onClick = {
            val intent = NavigationIntent.NavigateToShare(
                text = text,
            )
            navigate(intent)
        },
    )
} else {
    null
}
