package com.mahdiwafy.keyvault.feature.send.add

import com.mahdiwafy.keyvault.common.model.create.CreateSendRequest
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.feature.fileupload.isBitwardenUploadFileSizeAllowed
import com.mahdiwafy.keyvault.feature.fileupload.toAttachmentFileMetadata

internal fun selectedFileToCreateSendFile(
    selectedFile: FilePickerResult?,
): CreateSendRequest.File {
    if (!isBitwardenUploadFileSizeAllowed(selectedFile?.size)) {
        return CreateSendRequest.File()
    }

    val metadata = selectedFile?.toAttachmentFileMetadata()
    return CreateSendRequest.File(
        uri = metadata?.uriString,
        name = metadata?.name,
        size = metadata?.size,
    )
}
