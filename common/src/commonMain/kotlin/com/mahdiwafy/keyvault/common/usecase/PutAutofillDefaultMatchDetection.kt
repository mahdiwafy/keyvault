package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DSecret

interface PutAutofillDefaultMatchDetection : (DSecret.Uri.MatchType) -> IO<Unit>
