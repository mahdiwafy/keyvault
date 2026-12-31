package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface PutScreenState : (
    String,
    Map<String, Any?>,
) -> IO<Unit>
