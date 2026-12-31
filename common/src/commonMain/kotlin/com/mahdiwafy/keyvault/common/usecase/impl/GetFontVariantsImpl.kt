package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AppFont
import com.mahdiwafy.keyvault.common.usecase.GetFontVariants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetFontVariantsImpl : GetFontVariants {
    private val variants = mutableListOf<AppFont?>().apply {
        this += null
        this += AppFont.entries
    }

    override fun invoke(): Flow<List<AppFont?>> = flowOf(variants)
}
