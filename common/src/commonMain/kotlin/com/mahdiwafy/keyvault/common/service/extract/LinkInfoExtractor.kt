package com.mahdiwafy.keyvault.common.service.extract

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.LinkInfo
import kotlin.reflect.KClass

interface LinkInfoExtractor<From, To> where From : LinkInfo, To : LinkInfo {
    val from: KClass<From>
    val to: KClass<To>

    fun extractInfo(
        uri: From,
    ): IO<To>

    fun handles(uri: From): Boolean
}
