package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface RePromptCipherById : (
    Set<String>,
    Boolean,
) -> IO<Unit>
