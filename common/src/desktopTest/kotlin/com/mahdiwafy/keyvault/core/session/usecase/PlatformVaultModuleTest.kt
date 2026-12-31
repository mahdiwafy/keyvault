package com.mahdiwafy.keyvault.core.session.usecase

import arrow.optics.Getter
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.AutofillHint
import com.mahdiwafy.keyvault.common.model.AutofillTarget
import com.mahdiwafy.keyvault.common.model.DEquivalentDomains
import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory
import com.mahdiwafy.keyvault.common.model.LinkInfoPlatform
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.service.browser.LastTwoLabelsTldService
import com.mahdiwafy.keyvault.common.usecase.CipherUrlCheck
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.GetEquivalentDomains
import com.mahdiwafy.keyvault.common.usecase.GetSuggestions
import com.mahdiwafy.keyvault.common.usecase.GetUrlBlocks
import com.mahdiwafy.keyvault.common.usecase.impl.GetSuggestionsImpl
import com.mahdiwafy.keyvault.di.KoinVaultSessionFactory
import com.mahdiwafy.keyvault.di.resolve
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherUrlCheckImpl
import com.mahdiwafy.keyvault.keyvault.test.RecordingLogRepository
import com.mahdiwafy.keyvault.keyvault.test.createSecret
import io.ktor.http.Url
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.koin.core.Koin
import org.koin.dsl.module

/** The vault of the desktop app matches logins to web pages, which the browser extension asks for. */
class PlatformVaultModuleTest {
    @Test
    fun `the vault binds the suggestions of the shared matcher`() = runTest {
        val application = Koin().apply {
            loadModules(
                listOf(
                    PlatformVaultModule().module,
                    module {
                        single<GetAutofillDefaultMatchDetection> {
                            object : GetAutofillDefaultMatchDetection {
                                override fun invoke(): Flow<DSecret.Uri.MatchType> =
                                    flowOf(DSecret.Uri.MatchType.default)
                            }
                        }
                        single<GetUrlBlocks> {
                            object : GetUrlBlocks {
                                override fun invoke(): Flow<List<DGlobalUrlBlock>> = flowOf(emptyList())
                            }
                        }
                        single<CipherUrlCheck> { CipherUrlCheckImpl(LastTwoLabelsTldService) }
                    },
                ),
                allowOverride = false,
            )
        }
        try {
            val session = KoinVaultSessionFactory(application)
                .create(MasterKey(MasterKdfVersion.V1, byteArrayOf(1)))
            val getSuggestions = checkNotNull(session.resolve { get<GetSuggestions<Any?>>() })
            assertIs<GetSuggestionsImpl>(getSuggestions)

            val match = createSecret(
                id = "match",
                uris = listOf(DSecret.Uri(uri = "https://example.com")),
                login = DSecret.Login(username = "alice"),
            )
            val other = createSecret(
                id = "other",
                uris = listOf(DSecret.Uri(uri = "https://other.org")),
                login = DSecret.Login(username = "bob"),
            )
            val url = Url("https://login.example.com/")
            val target = AutofillTarget(
                links = listOf(LinkInfoPlatform.Web(url = url, frontPageUrl = url)),
                hints = listOf(AutofillHint.USERNAME, AutofillHint.PASSWORD),
            )
            val equivalentDomains = EquivalentDomainsBuilderFactory(
                logRepository = RecordingLogRepository(),
                getEquivalentDomains = object : GetEquivalentDomains {
                    override fun invoke(): Flow<List<DEquivalentDomains>> = flowOf(emptyList())
                },
            )
            val suggestions = getSuggestions(listOf(match, other), Getter { it as DSecret }, target, equivalentDomains)
                .bind()
            assertEquals(listOf<Any?>(match), suggestions)
            session.close()
        } finally {
            application.close()
        }
    }
}
