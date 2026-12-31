package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cached
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.io.parallel
import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.BreachesLocalDataSource
import com.mahdiwafy.keyvault.common.service.hibp.passwords.PasswordPwnageDataSourceLocal
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.util.isRelease
import kotlinx.coroutines.flow.flow
import org.koin.core.scope.Scope

fun settingClearCache(
    koinScope: Scope,
) = settingClearCache(
    breachesLocalDataSource = koinScope.get(),
//    accountPwnageDataSourceLocal = koinScope.get(),
    passwordPwnageDataSourceLocal = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingClearCache(
    breachesLocalDataSource: BreachesLocalDataSource,
//    accountPwnageDataSourceLocal: AccountPwnageDataSourceLocal,
    passwordPwnageDataSourceLocal: PasswordPwnageDataSourceLocal,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = flow {
    val component = if (!isRelease) {
        SettingIi {
            SettingClearCache(
                onClick = {
                    listOf(
                        breachesLocalDataSource.clear(),
//                        accountPwnageDataSourceLocal.clear(),
                        passwordPwnageDataSourceLocal.clear(),
                    )
                        .parallel(parallelism = 1)
                        .launchIn(windowCoroutineScope)
                },
            )
        }
    } else {
        null
    }
    emit(component)
}

@Composable
private fun SettingClearCache(
    onClick: (() -> Unit),
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.Cached,
        subIcon = Icons.Outlined.Remove,
        title = "Clear cache",
        onClick = onClick,
    )
}
