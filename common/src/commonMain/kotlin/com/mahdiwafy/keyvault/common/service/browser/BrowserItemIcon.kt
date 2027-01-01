package com.mahdiwafy.keyvault.common.service.browser

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.icon.IconPng
import com.mahdiwafy.keyvault.core.store.bitwarden.VaultEntryIcon
import com.mahdiwafy.keyvault.feature.browserextension.protocol.BrowserItemIcon

internal fun DSecret.browserIcon(include: Boolean?): BrowserItemIcon? {
    if (include != true) return null
    val predefined = customIcon?.takeUnless { it == VaultEntryIcon.Key }?.name
    val png = iconImage?.png?.takeIf(IconPng::isValid)
    return if (predefined == null && png == null) null else BrowserItemIcon(predefined, png)
}
