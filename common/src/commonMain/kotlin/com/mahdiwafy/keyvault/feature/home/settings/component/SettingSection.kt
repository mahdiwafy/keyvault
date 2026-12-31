package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingItemArgs
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import kotlinx.coroutines.flow.flowOf
import org.koin.core.scope.Scope

fun settingSectionProvider(
    koinScope: Scope,
) = settingSectionProvider()

fun settingSectionProvider(): SettingComponent = kotlin.run {
    val item = SettingIi {
        val text = run {
            val args = LocalSettingItemArgs.current as? SettingSectionArgs
            args?.title
                ?.let { textResource(it) }
        }

        Section(
            text = text,
        )
    }
    flowOf(item)
}

data class SettingSectionArgs(
    val title: TextHolder? = null,
)
