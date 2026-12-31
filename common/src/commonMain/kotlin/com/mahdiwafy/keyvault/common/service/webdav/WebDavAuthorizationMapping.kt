package com.mahdiwafy.keyvault.common.service.webdav

import com.mahdiwafy.keyvault.common.model.Password
import com.mahdiwafy.keyvault.common.model.WebDavCredentials
import com.mahdiwafy.keyvault.common.model.WebDavLocation
import com.mahdiwafy.keyvault.util.webdav.WebDavAuthorization

fun webDavAuthorizationOf(
    username: String?,
    password: Password?,
): WebDavAuthorization? = WebDavCredentials.of(
    username = username,
    password = password,
)?.toWebDavAuthorization()

fun WebDavCredentials.toWebDavAuthorization(
): WebDavAuthorization = WebDavAuthorization.Basic(
    username = username,
    password = password?.value.orEmpty(),
)

fun WebDavLocation.toWebDavAuthorization(
): WebDavAuthorization? = credentials
    ?.toWebDavAuthorization()
