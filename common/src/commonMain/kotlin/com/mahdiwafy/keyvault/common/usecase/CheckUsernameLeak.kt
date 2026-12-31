package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.CheckUsernameLeakRequest
import com.mahdiwafy.keyvault.common.model.DHibpC

interface CheckUsernameLeak : (
    CheckUsernameLeakRequest,
) -> IO<DHibpC>
