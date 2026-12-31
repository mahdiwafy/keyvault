package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.feature.favicon.IconRequest

/**
 * Downloads the image of an icon, or emits `null` if the
 * icon must not or can not be downloaded.
 */
interface GetIconImage : (IconRequest) -> IO<ByteArray?>
