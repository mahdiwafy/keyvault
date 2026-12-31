package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.PasskeyRelayServer
import kotlinx.coroutines.flow.Flow

interface GetPasskeyRelayServer : () -> Flow<PasskeyRelayServer>
