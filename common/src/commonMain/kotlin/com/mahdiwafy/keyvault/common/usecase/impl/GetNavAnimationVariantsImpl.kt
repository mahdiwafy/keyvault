package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.NavAnimation
import com.mahdiwafy.keyvault.common.usecase.GetNavAnimationVariants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetNavAnimationVariantsImpl : GetNavAnimationVariants {
    private val variants = NavAnimation.entries

    override fun invoke(): Flow<List<NavAnimation>> = flowOf(variants)
}
