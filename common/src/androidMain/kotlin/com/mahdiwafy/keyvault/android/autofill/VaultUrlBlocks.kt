package com.mahdiwafy.keyvault.android.autofill

import com.mahdiwafy.keyvault.common.model.AutofillTarget
import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomains
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory
import com.mahdiwafy.keyvault.common.model.LinkInfoPlatform
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.usecase.BlockedUrlCheck
import com.mahdiwafy.keyvault.common.usecase.GetAutofillBlockedUrisExposed
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.GetUrlBlocks
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.matching
import com.mahdiwafy.keyvault.di.resolve
import kotlinx.coroutines.flow.first

/**
 * What the unlocked vault adds to a check of the blocked URIs: all of its rules, also the
 * ones that are not exposed, and the equivalent domains of all of its accounts, since an
 * offer to save a login belongs to no account.
 */
class VaultUrlBlocks(
    private val getUrlBlocks: GetUrlBlocks,
    private val equivalentDomainsBuilderFactory: EquivalentDomainsBuilderFactory,
) {
    suspend fun rules(): List<DGlobalUrlBlock> = getUrlBlocks().first()

    suspend fun equivalentDomains(): EquivalentDomains = equivalentDomainsBuilderFactory
        .build()
        .getAndCacheAll()
}

/**
 * Returns what the unlocked vault adds to a check of the blocked URIs, or `null` while the
 * vault is locked. Reads only the session, not the list of ciphers.
 */
suspend fun GetVaultSession.vaultUrlBlocksOrNull(): VaultUrlBlocks? =
    (invoke().first() as? MasterSession.Key)
        ?.session
        ?.resolve {
            VaultUrlBlocks(
                getUrlBlocks = get<GetUrlBlocks>(),
                equivalentDomainsBuilderFactory = get<EquivalentDomainsBuilderFactory>(),
            )
        }

/**
 * The enabled blocked URIs that match any of the [urls]: the [exposed] ones, and with the
 * [vault] unlocked, its own ones too. The equivalent domains count only while the vault is
 * unlocked: the locked vault has none.
 */
suspend fun BlockedUrlCheck.matchingWithVault(
    urls: Collection<String>,
    exposed: List<DGlobalUrlBlock>,
    vault: VaultUrlBlocks?,
    defaultMatchDetection: DSecret.Uri.MatchType,
): List<DGlobalUrlBlock> = matching(
    rules = exposed + vault?.rules().orEmpty(),
    urls = urls,
    defaultMatchDetection = defaultMatchDetection,
    equivalentDomains = vault?.equivalentDomains() ?: EquivalentDomains(domains = emptyMap()),
)

/**
 * Finds the enabled blocked URIs that match an autofill target, with the
 * rules the autofill service uses.
 */
class AutofillUrlBlockCheck(
    private val blockedUrlCheck: BlockedUrlCheck,
    private val getBlockedUrisExposed: GetAutofillBlockedUrisExposed,
    private val getDefaultMatchDetection: GetAutofillDefaultMatchDetection,
) {
    /**
     * The enabled blocked URIs that match the [autofillTarget]: the exposed
     * ones, and with the [vault] unlocked, the vault's own ones too.
     */
    suspend fun matching(
        autofillTarget: AutofillTarget,
        vault: VaultUrlBlocks?,
    ): List<DGlobalUrlBlock> {
        val autofillTargetUris = autofillTarget
            .links
            .mapNotNull { link ->
                when (link) {
                    is LinkInfoPlatform.Android -> link.uri
                    is LinkInfoPlatform.Web -> link.url
                        .toString()
                    else -> null
                }
            }
        // While the vault is locked, we can not get the equivalent domains
        // list. Later it will be nice to have it as a part of 'exposed' database
        // by for now we just ignore it.
        return blockedUrlCheck.matchingWithVault(
            urls = autofillTargetUris,
            exposed = getBlockedUrisExposed().first(),
            vault = vault,
            defaultMatchDetection = getDefaultMatchDetection().first(),
        )
    }
}
