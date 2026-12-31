package com.mahdiwafy.keyvault.android

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.runtime.*
import com.mahdiwafy.keyvault.di.KeyVaultKoinOwner
import com.mahdiwafy.keyvault.feature.generator.GeneratorRoute
import com.mahdiwafy.keyvault.feature.home.HomeLayout
import com.mahdiwafy.keyvault.feature.home.LocalHomeLayout
import com.mahdiwafy.keyvault.feature.navigation.NavigationNode

class GeneratorActivity : BaseActivity(), KeyVaultKoinOwner {
    companion object {
        private const val GENERATOR_STORAGE_KEY = "generator_standalone"

        fun getIntent(
            context: Context,
        ): Intent = Intent(context, GeneratorActivity::class.java)
    }

    @SuppressLint("RestrictedApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    @Composable
    override fun Content() {
        CompositionLocalProvider(
            LocalHomeLayout provides HomeLayout.Vertical,
        ) {
            val route = GeneratorRoute(
                args = GeneratorRoute.Args(
                    username = true,
                    password = true,
                    sshKey = false,
                    storageKey = GENERATOR_STORAGE_KEY,
                ),
            )
            NavigationNode(
                id = "generator",
                route = route,
            )
        }
    }
}
