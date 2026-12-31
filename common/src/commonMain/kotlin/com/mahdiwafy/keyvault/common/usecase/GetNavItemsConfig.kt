package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.NavItemsConfig
import kotlinx.coroutines.flow.StateFlow

interface GetNavItemsConfig : () -> StateFlow<NavItemsConfig>
