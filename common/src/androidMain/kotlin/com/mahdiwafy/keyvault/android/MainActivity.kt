package com.mahdiwafy.keyvault.android

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.content.pm.ShortcutManagerCompat
import com.mahdiwafy.keyvault.AppMode
import com.mahdiwafy.keyvault.LocalAppMode
import com.mahdiwafy.keyvault.android.sharing.AndroidVaultShareForeground
import com.mahdiwafy.keyvault.android.util.ShortcutIds
import com.mahdiwafy.keyvault.common.service.deeplink.DeeplinkService
import com.mahdiwafy.keyvault.feature.keyvault.AppRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationNode
import com.mahdiwafy.keyvault.platform.recordLog

class MainActivity : BaseActivity() {
    companion object {
        fun getIntent(
            context: Context,
        ): Intent = Intent(context, MainActivity::class.java)
    }

    private val deeplinkService by lazy { koin.get<DeeplinkService>() }

    @Composable
    override fun Content() {
        Column {
            CompositionLocalProvider(
                LocalAppMode provides AppMode.Main,
            ) {
                NavigationNode(
                    id = "App:Main",
                    route = AppRoute,
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recordLog("Opened main activity")
        updateDeeplinkFromIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        updateDeeplinkFromIntent(intent)
    }

    private fun updateDeeplinkFromIntent(intent: Intent) {
        if (intent.hasExtra(DeeplinkService.VAULT_SHARE)) {
            koin.getOrNull<AndroidVaultShareForeground>()?.lookup(intent)?.let { request ->
                deeplinkService.put(DeeplinkService.VAULT_SHARE, request.id)
            }
        }
        val customFilter = intent.getStringExtra("customFilter")
        if (customFilter != null) {
            ShortcutManagerCompat.reportShortcutUsed(
                this,
                ShortcutIds.forFilter(customFilter),
            )
            deeplinkService.put(DeeplinkService.CUSTOM_FILTER, customFilter)
        }

        val customHome = intent.getStringExtra("customHome")
        if (customHome != null) {
            deeplinkService.put(DeeplinkService.CUSTOM_HOME, customHome)
        }

        val dta = intent.data
        if (dta != null) {
            when {
                dta.scheme in setOf("bitwarden", "keyvault") &&
                    dta.host == "webauthn-callback" && dta.path.isNullOrEmpty() &&
                    dta.userInfo == null && dta.port == -1 -> {
                    val data = dta.getQueryParameter("data")
                    deeplinkService.put("webauthn-callback", data)
                    deeplinkService.put("webauthn-error", dta.getQueryParameter("error"))
                }
            }
        }
    }
}
