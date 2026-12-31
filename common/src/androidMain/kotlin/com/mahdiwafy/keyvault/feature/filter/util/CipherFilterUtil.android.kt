package com.mahdiwafy.keyvault.feature.filter.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AddToHomeScreen
import androidx.core.content.pm.ShortcutManagerCompat
import com.mahdiwafy.keyvault.android.util.ShortcutInfo
import com.mahdiwafy.keyvault.common.model.DCipherFilter
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.iconSmall

context(stateScope: RememberStateFlowScope)
actual fun CipherFilterUtil.addShortcutActionOrNull(
    filter: DCipherFilter,
): FlatItemAction? {
    val androidContext = stateScope.context.context
    if (!ShortcutManagerCompat.isRequestPinShortcutSupported(androidContext)) {
        return null
    }

    val shortcut = ShortcutInfo.forFilter(
        context = androidContext,
        filter = filter,
    )
    return FlatItemAction(
        leading = iconSmall(Icons.AutoMirrored.Outlined.AddToHomeScreen),
        title = Res.string.add_to_home_screen.wrap(),
        onClick = {
            ShortcutManagerCompat.requestPinShortcut(androidContext, shortcut, null)
        },
    )
}
