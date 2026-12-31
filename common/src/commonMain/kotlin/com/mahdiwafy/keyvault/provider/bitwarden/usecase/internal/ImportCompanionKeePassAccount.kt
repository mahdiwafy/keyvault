package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionKeePassPayload

object ImportCompanionKeePassAccount {
    data class Params(
        val payload: CompanionKeePassPayload,
        val databaseUri: String,
        val keyUri: String?,
    )
}

interface ImportCompanionKeePassAccountUseCase : (
    ImportCompanionKeePassAccount.Params,
) -> IO<AccountId>
