package com.mahdiwafy.keyvault.common.service.webdav

import com.mahdiwafy.keyvault.util.webdav.WebDavResource

val WebDavResource.isFileResource: Boolean
    get() = !isCollection

fun WebDavResource.takeFileResourceOrNull(): WebDavResource? =
    takeIf { resource -> resource.isFileResource }
