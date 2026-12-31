package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.usecase.CleanUpAttachment

object CleanUpAttachmentIos : CleanUpAttachment {
    override fun invoke(): IO<Int> = io(0)
}
