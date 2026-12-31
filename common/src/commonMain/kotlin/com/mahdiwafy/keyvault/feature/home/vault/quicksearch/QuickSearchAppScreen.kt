package com.mahdiwafy.keyvault.feature.home.vault.quicksearch

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.di.VaultSessionContent
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreen
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnCreate
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnLoading
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnUnlock
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationHost
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationStore
import com.mahdiwafy.keyvault.feature.navigation.NavigationNode
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter

@Composable
fun QuickSearchAppScreen() {
    ManualAppScreen { vaultState ->
        val updatedNavStore by rememberUpdatedState(LocalNavigationStore.current)
        val updatedNavHost by rememberUpdatedState(LocalNavigationHost.current)

        val vaultStateClassIsMain = vaultState is VaultState.Main
        remember(vaultStateClassIsMain) {
            if (vaultStateClassIsMain) {
                return@remember
            }

            updatedNavHost.saveRouters(
                store = updatedNavStore,
            )
        }

        when (vaultState) {
            is VaultState.Create -> ManualAppScreenOnCreate(vaultState)
            is VaultState.Unlock -> ManualAppScreenOnUnlock(vaultState)
            is VaultState.Loading -> ManualAppScreenOnLoading(vaultState)
            is VaultState.Main -> {
                VaultSessionContent(vaultState.session) {
                    NavigationRouter(
                        id = "quick_search",
                        initial = QuickSearchRoute,
                    ) { entries ->
                        NavigationNode(
                            entries = entries,
                        )
                    }
                }
            }
        }
    }
}
