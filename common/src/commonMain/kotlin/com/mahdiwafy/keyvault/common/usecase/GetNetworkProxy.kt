package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.NetworkProxyConfig
import kotlinx.coroutines.flow.Flow

interface GetNetworkProxy : () -> Flow<NetworkProxyConfig>
