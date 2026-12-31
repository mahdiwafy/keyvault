package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionBitwardenPayload

interface ImportCompanionBitwardenAccount : (
    CompanionBitwardenPayload,
) -> IO<AccountId>
