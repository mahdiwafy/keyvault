package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import kotlin.time.Instant

interface PutGpgKeyserverLastRefresh : (Instant?) -> IO<Unit>
