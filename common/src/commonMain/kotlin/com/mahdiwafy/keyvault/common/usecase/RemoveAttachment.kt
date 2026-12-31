package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.RemoveAttachmentRequest

interface RemoveAttachment : (List<RemoveAttachmentRequest>) -> IO<Unit>
