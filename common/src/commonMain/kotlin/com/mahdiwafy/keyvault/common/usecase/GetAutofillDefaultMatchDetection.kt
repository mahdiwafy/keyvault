package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DSecret
import kotlinx.coroutines.flow.Flow

interface GetAutofillDefaultMatchDetection : () -> Flow<DSecret.Uri.MatchType>
