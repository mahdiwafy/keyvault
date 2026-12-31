package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DSecret
import kotlinx.coroutines.flow.Flow

/** The items whose keys the SSH agent offers. */
interface GetSshAgentCiphers : () -> Flow<List<DSecret>>
