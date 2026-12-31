package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.common.model.create.CreateSendRequest

interface AddSend : (
    Map<String?, CreateSendRequest>,
) -> IO<List<String>>
