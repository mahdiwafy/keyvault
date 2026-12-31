package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomains
import com.mahdiwafy.keyvault.common.usecase.BlockedUrlCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUrlCheck

/**
 * @author Wafy
 */
class BlockedUrlCheckImpl(
    private val cipherUrlCheck: CipherUrlCheck,
) : BlockedUrlCheck {
    override fun invoke(
        uri: DGlobalUrlBlock,
        url: String,
        defaultMatchDetection: DSecret.Uri.MatchType,
        equivalentDomains: EquivalentDomains,
    ): IO<Boolean> = kotlin.run {
        val cipherUri = DSecret.Uri(
            uri = uri.uri,
            match = uri.mode.matchType,
        )
        cipherUrlCheck.invoke(
            cipherUri,
            url,
            defaultMatchDetection,
            equivalentDomains,
        )
    }
}
