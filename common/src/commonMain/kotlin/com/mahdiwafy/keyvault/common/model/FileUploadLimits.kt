package com.mahdiwafy.keyvault.common.model

// KDBX binary field sizes are signed 32-bit values, allowing roughly 2 GiB per attachment.
// We cap attachments at 500 MiB purely to avoid degrading sync performance too much.
internal const val FILE_UPLOAD_MAX_BYTES: Long = 500L * 1024L * 1024L

internal val FILE_UPLOAD_TOO_LARGE_MESSAGE =
    "Attachment file must be ${FILE_UPLOAD_MAX_BYTES / 1024L / 1024L} MB or smaller."
