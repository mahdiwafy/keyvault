package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import kotlin.time.Duration

interface PutBrowserExtensionApprovalTimeout : (Duration) -> IO<Unit>
