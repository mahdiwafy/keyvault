package com.mahdiwafy.keyvault.android.autofill

import arrow.optics.Getter
import com.mahdiwafy.keyvault.AppMode
import com.mahdiwafy.keyvault.android.AutofillActivity
import com.mahdiwafy.keyvault.android.AutofillSaveActivity
import com.mahdiwafy.keyvault.android.autofill.v2.model.NormalizedStructureV2
import com.mahdiwafy.keyvault.android.autofill.v2.model.ParseResultV2
import com.mahdiwafy.keyvault.autofillTarget
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.AutofillHint
import com.mahdiwafy.keyvault.common.model.DEquivalentDomains
import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryBridge
import com.mahdiwafy.keyvault.common.service.tld.TldService
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.GetEquivalentDomains
import com.mahdiwafy.keyvault.common.usecase.GetUrlBlocks
import com.mahdiwafy.keyvault.common.usecase.impl.GetSuggestionsImpl
import com.mahdiwafy.keyvault.feature.home.vault.add.AddRoute
import com.mahdiwafy.keyvault.feature.home.vault.add.of
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherUrlCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.autofill
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.autofill1
import com.mahdiwafy.keyvault.keyvault.test.createSecret
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AutofillLoopbackIntegrationTest {
    @Test
    fun `saved logins from embedded localhost apps match only their respective app`() = runTest {
        val appA = adapt("com.example.alpha")
        val appB = adapt("com.example.beta")
        val urisA = appA.savedLoginUris()
        val urisB = appB.savedLoginUris()
        val ciphers = listOf(secret("a", urisA), secret("b", urisB))

        assertEquals(listOf("androidapp://com.example.alpha"), urisA.map { it.uri })
        assertEquals(listOf("androidapp://com.example.beta"), urisB.map { it.uri })
        assertEquals(listOf("a"), suggestions(appA, ciphers))
        assertEquals(listOf("b"), suggestions(appB, ciphers))
    }

    @Test
    fun `existing localhost URI does not displace the current app login`() = runTest {
        val appA = adapt("com.example.alpha")
        val appB = adapt("com.example.beta")
        val ciphers = listOf(
            secret("a", appA.savedLoginUris() + DSecret.Uri("http://localhost")),
            secret("b", appB.savedLoginUris()),
        )

        assertEquals(listOf("b"), suggestions(appB, ciphers))
    }

    @Test
    fun `browser localhost login still saves and matches by web origin`() = runTest {
        val browser = adapt("org.mozilla.firefox")
        val uris = browser.savedLoginUris()
        val ciphers = listOf(
            secret("web", uris),
            secret("app", adapt("com.example.alpha").savedLoginUris()),
        )

        assertEquals(listOf("http://localhost"), uris.map { it.uri })
        assertEquals(listOf("web"), suggestions(browser, ciphers))
    }

    @Test
    fun `save URI for an existing embedded app login adds only the app URI`() {
        val structure = adapt("com.example.alpha")
        val uris = autofill1(
            applicationId = structure.applicationId,
            webDomain = structure.webDomain,
            webScheme = structure.webScheme,
        )

        assertEquals(listOf("androidapp://com.example.alpha"), uris.map { it.uri })
    }

    @Test
    fun `unknown requester with loopback has no matching or saved identity`() = runTest {
        val structure = adapt(null)
        val ciphers = listOf(secret("web", listOf(DSecret.Uri("http://localhost"))))

        assertTrue(structure.target().links.isEmpty())
        assertTrue(structure.savedLoginUris().isEmpty())
        assertTrue(suggestions(structure, ciphers).isEmpty())
    }

    private fun adapt(applicationId: String?) = ParseResultV2(
        structure = NormalizedStructureV2(
            applicationId = applicationId,
            webDomain = "localhost",
            webScheme = "http",
            webView = true,
        ),
    ).toAutofillStructure2()

    private fun AutofillStructure2.savedLoginUris(): List<DSecret.Uri> {
        val autofill = AddRoute.Args.Autofill.of(
            AutofillSaveActivity.Args(
                autofillStructure2 = this,
                applicationId = applicationId,
                webDomain = webDomain,
                webScheme = webScheme,
            ),
        )
        return emptyList<DSecret.Uri>().autofill(
            applicationId = autofill.applicationId,
            webDomain = autofill.webDomain,
            webScheme = autofill.webScheme,
        )
    }

    private fun AutofillStructure2.target() = AppMode.Pick(
        args = AutofillActivity.Args(
            autofillStructure2 = this,
            applicationId = applicationId,
            webDomain = webDomain,
            webScheme = webScheme,
        ),
        onAutofill = { _, _ -> },
    ).autofillTarget!!.copy(hints = listOf(AutofillHint.USERNAME, AutofillHint.PASSWORD))

    private fun secret(id: String, uris: List<DSecret.Uri>) = createSecret(
        id = id,
        uris = uris,
        login = DSecret.Login(username = "user", password = "password"),
    )

    private suspend fun suggestions(
        structure: AutofillStructure2,
        ciphers: List<DSecret>,
    ): List<String> {
        val getSuggestions = GetSuggestionsImpl(
            getAutofillDefaultMatchDetection = object : GetAutofillDefaultMatchDetection {
                override fun invoke() = flowOf(DSecret.Uri.MatchType.Domain)
            },
            getUrlBlocks = object : GetUrlBlocks {
                override fun invoke() = flowOf(emptyList<DGlobalUrlBlock>())
            },
            cipherUrlCheck = CipherUrlCheckImpl(object : TldService {
                override val version = "test"
                override fun getDomainName(host: String): IO<String> = { host }
            }),
        )
        val equivalentDomains = EquivalentDomainsBuilderFactory(
            logRepository = LogRepositoryBridge(emptyList()),
            getEquivalentDomains = object : GetEquivalentDomains {
                override fun invoke() = flowOf(emptyList<DEquivalentDomains>())
            },
        )
        return getSuggestions(
            ciphers = ciphers,
            getter = Getter { it as DSecret },
            target = structure.target(),
            equivalentDomainsBuilderFactory = equivalentDomains,
        ).bind().map { (it as DSecret).id }
    }
}
