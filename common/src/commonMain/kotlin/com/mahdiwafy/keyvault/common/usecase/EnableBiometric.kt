package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.WithBiometric

interface EnableBiometric : (
    MasterSession.Key?,
) -> IO<WithBiometric>
