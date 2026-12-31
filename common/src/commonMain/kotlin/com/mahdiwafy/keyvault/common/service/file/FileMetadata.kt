package com.mahdiwafy.keyvault.common.service.file

import kotlin.time.Instant

data class FileMetadata(
    val lastModified: Instant?,
    val size: Long?,
)
