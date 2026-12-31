package com.mahdiwafy.keyvault.feature.home.settings

import com.mahdiwafy.keyvault.feature.home.settings.component.SettingSectionArgs
import com.mahdiwafy.keyvault.feature.localization.TextHolder

sealed interface SettingPaneItem {
    val key: String

    data class Group(
        override val key: String,
        val title: TextHolder? = null,
        val list: List<Item>,
    ) : SettingPaneItem {
        fun toSectionArgs() = SettingSectionArgs(
            title = title,
        )
    }

    data class Item(
        override val key: String,
        val suffix: String = "",
    ) : SettingPaneItem
}
