package com.mahdiwafy.keyvault.di

import android.content.Context
import org.koin.core.Koin

/** Resolves the application-owned graph without a process-global Koin registry. */
fun Context.keyvaultKoin(): Koin =
    (applicationContext as KeyVaultKoinOwner).koin
