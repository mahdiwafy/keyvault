package com.mahdiwafy.keyvault.ui.tabs

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

enum class CallsTabs(
    override val key: String,
    override val title: TextHolder,
) : TabItem {
    RECENTS(
        key = "recents",
        title = TextHolder.Res(Res.string.ciphers_recently_opened),
    ),
    FAVORITES(
        key = "favorites",
        title = TextHolder.Res(Res.string.ciphers_often_opened),
    );

    companion object {
        val default get() = RECENTS
    }
}
