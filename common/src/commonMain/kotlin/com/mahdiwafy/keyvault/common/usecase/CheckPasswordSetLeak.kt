package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.CheckPasswordSetLeakRequest
import com.mahdiwafy.keyvault.common.model.PasswordPwnage

interface CheckPasswordSetLeak : (
    CheckPasswordSetLeakRequest,
) -> IO<Map<String, PasswordPwnage?>>
