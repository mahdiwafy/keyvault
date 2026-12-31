package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import kotlin.time.Duration

interface PutGpgAgentApprovalWindow : (Duration) -> IO<Unit>
