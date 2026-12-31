package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.runCatchingNonFatal
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomains

interface CipherUrlDuplicateCheck : (
    DSecret.Uri,
    DSecret.Uri,
    DSecret.Uri.MatchType,
    EquivalentDomains,
) -> IO<DSecret.Uri?> {
    fun interface Prepared {
        suspend operator fun invoke(a: Int, b: Int): Boolean
    }

    /** A matcher for serial comparisons of URI pairs within one item. */
    fun prepare(
        uris: List<DSecret.Uri>,
        defaultMatchDetection: DSecret.Uri.MatchType,
        equivalentDomains: EquivalentDomains,
    ): Prepared = Prepared { i, j ->
        invoke(uris[i], uris[j], defaultMatchDetection, equivalentDomains).bind() != null
    }
}

// A malformed URI must not prevent checks of the remaining pairs.
internal suspend inline fun CipherUrlDuplicateCheck.Prepared.matchesOrFalse(a: Int, b: Int): Boolean =
    runCatchingNonFatal { invoke(a, b) }.getOrDefault(false)
