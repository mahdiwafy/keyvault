package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AttachmentPreviewPayload
import com.mahdiwafy.keyvault.common.model.AttachmentPreviewRequest

interface GetAttachmentPreview : (AttachmentPreviewRequest) -> IO<AttachmentPreviewPayload>
