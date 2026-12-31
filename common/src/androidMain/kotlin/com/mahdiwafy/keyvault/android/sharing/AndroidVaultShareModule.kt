package com.mahdiwafy.keyvault.android.sharing

import com.mahdiwafy.keyvault.common.service.browser.VaultShareForeground
import com.mahdiwafy.keyvault.common.service.browser.VaultShareSessionManager
import com.mahdiwafy.keyvault.di.VaultScopeSource
import com.mahdiwafy.keyvault.di.VaultSessionScope
import org.koin.dsl.bind
import org.koin.dsl.module

class AndroidVaultShareModule {
    val module = module {
        single { AndroidVaultShareForeground(get()) } bind VaultShareForeground::class
        scope<VaultSessionScope> {
            scoped {
                VaultShareSessionManager(
                    vault = checkNotNull(getSource<VaultScopeSource>()).coroutineScope,
                    foreground = get(),
                )
            }
        }
    }
}
