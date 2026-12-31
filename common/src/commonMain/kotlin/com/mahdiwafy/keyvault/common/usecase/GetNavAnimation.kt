package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.NavAnimation
import kotlinx.coroutines.flow.StateFlow

interface GetNavAnimation : () -> StateFlow<NavAnimation>
