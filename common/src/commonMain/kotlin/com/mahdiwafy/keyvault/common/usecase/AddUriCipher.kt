package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AddUriCipherRequest

fun AddUriCipherRequest.isEmpty() =
    applicationId == null &&
            webDomain == null &&
            webScheme == null

interface AddUriCipher : (
    AddUriCipherRequest,
) -> IO<Boolean>
