package com.mahdiwafy.keyvault.feature.keyvault.main

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.AppMode
import com.mahdiwafy.keyvault.LocalAppMode
import com.mahdiwafy.keyvault.feature.home.HomeScreen

@OptIn(kotlin.time.ExperimentalTime::class)
@Composable
fun MainScreen() {
    val navBarVisible = LocalAppMode.current is AppMode.Main
    HomeScreen(
        navBarVisible = navBarVisible,
    )
}
