package com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.ui.tabs.TabItem

data class TwoFactorProviderItem(
    override val key: String,
    override val title: TextHolder,
    val checked: Boolean,
    val onClick: (() -> Unit)? = null,
) : TabItem