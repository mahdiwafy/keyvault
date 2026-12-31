package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AppTheme
import com.mahdiwafy.keyvault.common.usecase.GetThemeVariants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetThemeVariantsImpl : GetThemeVariants {
    private val variants = mutableListOf<AppTheme?>().apply {
        this += null
        this += AppTheme.entries
    }

    override fun invoke(): Flow<List<AppTheme?>> = flowOf(variants)
}
