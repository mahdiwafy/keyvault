package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.PutProfileHiddenRequest

interface PutProfileHidden : (
    PutProfileHiddenRequest,
) -> IO<Boolean>
