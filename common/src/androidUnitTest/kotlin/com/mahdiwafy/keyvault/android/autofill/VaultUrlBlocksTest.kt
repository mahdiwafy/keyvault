package com.mahdiwafy.keyvault.android.autofill

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DEquivalentDomains
import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomains
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory
import com.mahdiwafy.keyvault.common.model.MatchDetection
import com.mahdiwafy.keyvault.common.model.UrlBlockScope
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryBridge
import com.mahdiwafy.keyvault.common.usecase.BlockedUrlCheck
import com.mahdiwafy.keyvault.common.usecase.GetAutofillBlockedUrisExposed
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.GetEquivalentDomains
import com.mahdiwafy.keyvault.common.usecase.GetUrlBlocks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class VaultUrlBlocksTest {
    private val exposed = rule("Exposed", uri = "example.com")

    private val app = rule("App", uri = "com.example.app")

    /** A rule only the vault holds: it is not exposed. */
    private val hidden = rule("Hidden", uri = "shop.example", exposed = false)

    private val vault = VaultUrlBlocks(
        getUrlBlocks = object : GetUrlBlocks {
            override fun invoke(): Flow<List<DGlobalUrlBlock>> = flowOf(listOf(hidden))
        },
        equivalentDomainsBuilderFactory = EquivalentDomainsBuilderFactory(
            logRepository = LogRepositoryBridge(emptyList()),
            getEquivalentDomains = object : GetEquivalentDomains {
                override fun invoke(): Flow<List<DEquivalentDomains>> = flowOf(
                    listOf(
                        group(accountId = "a", "example.com", "example.net"),
                        group(accountId = "b", "shop.example", "shop.test"),
                    ),
                )
            },
        ),
    )

    @Test
    fun `the locked vault matches the exposed rules without equivalent domains`() = runTest {
        assertEquals(listOf(exposed), matching("https://example.com", vault = null))
        assertEquals(emptyList(), matching("https://example.net", vault = null))
        assertEquals(emptyList(), matching("https://shop.example", vault = null))
    }

    @Test
    fun `the unlocked vault adds its rules and the equivalent domains of all accounts`() = runTest {
        assertEquals(listOf(exposed), matching("https://example.net", vault = vault))
        assertEquals(listOf(hidden), matching("https://shop.test", vault = vault))
    }

    @Test
    fun `an autofill target matches by its app and its website`() = runTest {
        val check = AutofillUrlBlockCheck(
            blockedUrlCheck = HostCheck,
            getBlockedUrisExposed = object : GetAutofillBlockedUrisExposed {
                override fun invoke(): Flow<List<DGlobalUrlBlock>> = flowOf(listOf(exposed, app))
            },
            getDefaultMatchDetection = object : GetAutofillDefaultMatchDetection {
                override fun invoke(): Flow<DSecret.Uri.MatchType> = flowOf(DSecret.Uri.MatchType.Domain)
            },
        )

        assertEquals(
            listOf(exposed, app),
            check.matching(autofillTargetOf("com.example.app", "example.com", null, emptyList()), vault = null),
        )
        assertEquals(
            listOf(hidden),
            check.matching(autofillTargetOf(null, "shop.test", null, emptyList()), vault = vault),
        )
    }

    private suspend fun matching(
        url: String,
        vault: VaultUrlBlocks?,
    ): List<DGlobalUrlBlock> = HostCheck.matchingWithVault(
        urls = listOf(url),
        exposed = listOf(exposed),
        vault = vault,
        defaultMatchDetection = DSecret.Uri.MatchType.Domain,
    )

    /** Matches the host of a URL, or any host equivalent to the URI of the rule. */
    private object HostCheck : BlockedUrlCheck {
        override fun invoke(
            rule: DGlobalUrlBlock,
            url: String,
            defaultMatchDetection: DSecret.Uri.MatchType,
            equivalentDomains: EquivalentDomains,
        ): IO<Boolean> = {
            url.substringAfter("://") in equivalentDomains.findEqDomains(rule.uri)
        }
    }

    private fun rule(
        name: String,
        uri: String,
        exposed: Boolean = true,
    ) = DGlobalUrlBlock(
        name = name,
        description = "",
        uri = uri,
        mode = MatchDetection.Host,
        createdDate = Instant.DISTANT_PAST,
        enabled = true,
        exposed = exposed,
        scope = UrlBlockScope.SAVE,
    )

    private fun group(
        accountId: String,
        vararg domains: String,
    ) = DEquivalentDomains(
        id = "$accountId:${domains.first()}",
        accountId = accountId,
        global = false,
        excluded = false,
        domains = domains.toList(),
    )
}
