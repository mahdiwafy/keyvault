package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.NavItemsConfig
import kotlinx.coroutines.flow.Flow

interface GetPersistedNavItemsConfig : () -> Flow<NavItemsConfig?>
