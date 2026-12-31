package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetNavAnimation
import com.mahdiwafy.keyvault.common.usecase.GetNavAnimationVariants
import com.mahdiwafy.keyvault.common.usecase.PutNavAnimation
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatDropdown
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingNavAnimationProvider(
    koinScope: Scope,
) = settingNavAnimationProvider(
    getNavAnimation = koinScope.get(),
    getNavAnimationVariants = koinScope.get(),
    putNavAnimation = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingNavAnimationProvider(
    getNavAnimation: GetNavAnimation,
    getNavAnimationVariants: GetNavAnimationVariants,
    putNavAnimation: PutNavAnimation,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getNavAnimation(),
    getNavAnimationVariants(),
) { navAnimation, variants ->
    val text = textResource(navAnimation.title, context)
    val dropdown = variants
        .map { navAnimationVariant ->
            val actionSelected = navAnimationVariant == navAnimation
            val actionTitle = navAnimationVariant.title.wrap()
            FlatItemAction(
                id = "settings.navAnimation.${navAnimationVariant.name}",
                title = actionTitle,
                selected = actionSelected,
                onClick = {
                    putNavAnimation(navAnimationVariant)
                        .launchIn(windowCoroutineScope)
                },
            )
        }

    SettingIi(
        search = SettingIi.Search(
            group = "nav_animation",
            tokens = listOf(
                "navigation",
                "animation",
                "crossfade",
            ),
        ),
    ) {
        SettingNavAnimation(
            text = text,
            dropdown = dropdown,
        )
    }
}

@Composable
private fun SettingNavAnimation(
    text: String,
    dropdown: List<FlatItemAction>,
) {
    LocalSettingPaneComponents.current.KgPicker(
        icon = Icons.Outlined.Animation,
        title = stringResource(Res.string.pref_item_nav_animation_title),
        text = text,
        dropdown = dropdown,
    )
}
