package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.CipherId
import com.mahdiwafy.keyvault.common.model.PatchSendRequest

interface MarkWatchtowerAlertAsRead : (
    CipherId,
) -> IO<Unit>
