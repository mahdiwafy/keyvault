package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.keyvault.test.createSecret

/** A login whose URIs match each of the [urls] by domain. */
internal fun domainLoginSecret(
    vararg urls: String,
): DSecret = createSecret(
    id = "cipher",
    name = "Login",
    accountId = "account",
    uris = urls.map { url ->
        DSecret.Uri(
            uri = url,
            match = DSecret.Uri.MatchType.Domain,
        )
    },
    login = DSecret.Login(),
    createdDate = null,
)
