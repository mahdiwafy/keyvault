package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.EquivalentDomains
import com.mahdiwafy.keyvault.common.model.DSecret

interface CipherUrlCheck : (
    DSecret.Uri,
    String,
    DSecret.Uri.MatchType,
    EquivalentDomains,
) -> IO<Boolean> {
    /** A request-local checker for many vault items against the same website host. */
    fun forRepeatedChecks(targetHost: String): CipherUrlCheck = this
}
