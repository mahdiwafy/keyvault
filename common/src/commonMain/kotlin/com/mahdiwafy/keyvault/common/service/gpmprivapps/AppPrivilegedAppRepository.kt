package com.mahdiwafy.keyvault.common.service.gpmprivapps

import com.mahdiwafy.keyvault.common.model.DPrivilegedApp
import kotlinx.coroutines.flow.Flow

interface AppPrivilegedAppRepository {
    fun get(): Flow<List<DPrivilegedApp>>
}
