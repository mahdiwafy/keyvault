package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.build.LocaleConfig
import com.mahdiwafy.keyvault.common.usecase.GetLocaleVariants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetLocaleVariantsImpl : GetLocaleVariants {
    private val variants = listOf<String?>(null) + LocaleConfig.locales

    override fun invoke(): Flow<List<String?>> = flowOf(variants)
}
