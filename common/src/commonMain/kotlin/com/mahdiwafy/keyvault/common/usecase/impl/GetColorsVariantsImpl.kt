package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AppColors
import com.mahdiwafy.keyvault.common.usecase.GetColorsVariants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetColorsVariantsImpl : GetColorsVariants {
    private val variants = mutableListOf<AppColors?>().apply {
        this += null
        this += AppColors.entries
    }

    override fun invoke(): Flow<List<AppColors?>> = flowOf(variants)
}
