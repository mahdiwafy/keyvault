package com.mahdiwafy.keyvault.feature.home.settings.shortcuts

import com.mahdiwafy.keyvault.common.model.GlobalShortcutBinding
import com.mahdiwafy.keyvault.common.model.GlobalShortcutKey
import com.mahdiwafy.keyvault.feature.navigation.keyboard.shortcutKeys
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.key.toText
import com.mahdiwafy.keyvault.ui.shortcut.shortcutText

internal fun GlobalShortcutBinding.displayText(platform: Platform = CurrentPlatform): String =
    shortcutText(
        keyLabel = key.displayText(),
        ctrl = ctrl,
        shift = shift,
        alt = alt,
        meta = meta,
        platform = platform,
    ).text

// Platform key names spell some symbols out, e.g. "Back Slash" on desktop.
internal fun GlobalShortcutKey.displayText(): String =
    when (this) {
        GlobalShortcutKey.Backslash -> "\\"
        else -> shortcutKeys.getValue(this).toText()
    }
