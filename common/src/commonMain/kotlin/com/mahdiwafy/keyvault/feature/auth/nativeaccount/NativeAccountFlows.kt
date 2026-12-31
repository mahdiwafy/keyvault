package com.mahdiwafy.keyvault.feature.auth.nativeaccount

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal suspend fun VaultDatabaseManager.nativeTokenFlow(accountId: String): Flow<NativeAccountToken?> =
    get().bind().accountQueries.getByAccountId(accountId).asFlow()
        .mapToOneOrNull(Dispatchers.IO)
        .map { it?.data_ as? NativeAccountToken }
