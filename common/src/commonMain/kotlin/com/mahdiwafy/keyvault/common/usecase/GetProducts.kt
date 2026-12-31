package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.Product
import kotlinx.coroutines.flow.Flow

interface GetProducts : () -> Flow<List<Product>?>
