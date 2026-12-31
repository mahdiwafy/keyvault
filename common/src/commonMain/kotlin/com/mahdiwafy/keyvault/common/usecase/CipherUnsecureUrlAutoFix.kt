package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface CipherUnsecureUrlAutoFix : (
    Map<String, Set<String>>,
) -> IO<Unit>
