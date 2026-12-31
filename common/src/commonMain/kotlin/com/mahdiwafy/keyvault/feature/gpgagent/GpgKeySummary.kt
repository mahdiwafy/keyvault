package com.mahdiwafy.keyvault.feature.gpgagent

import com.mahdiwafy.keyvault.common.service.gpgagent.chunkedGpgFingerprint
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope

internal suspend fun RememberStateFlowScope.gpgKeyDescription(
    fingerprint: String?,
): String? {
    return fingerprint?.chunkedGpgFingerprint()
}
