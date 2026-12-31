package com.mahdiwafy.keyvault.feature.auth.keepass

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.ui.tabs.TabItem

data class KeePassLoginType(
    override val key: String,
    override val title: TextHolder,
    val checked: Boolean,
    val onClick: (() -> Unit)? = null,
) : TabItem
