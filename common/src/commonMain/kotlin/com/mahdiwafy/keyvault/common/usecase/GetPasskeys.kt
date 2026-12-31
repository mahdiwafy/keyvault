package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.passkey.PassKeyServiceInfo

interface GetPasskeys : () -> IO<List<PassKeyServiceInfo>>
