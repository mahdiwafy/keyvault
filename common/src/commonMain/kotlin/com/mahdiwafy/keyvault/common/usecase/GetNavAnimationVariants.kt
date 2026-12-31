package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.NavAnimation
import kotlinx.coroutines.flow.Flow

interface GetNavAnimationVariants : () -> Flow<List<NavAnimation>>
