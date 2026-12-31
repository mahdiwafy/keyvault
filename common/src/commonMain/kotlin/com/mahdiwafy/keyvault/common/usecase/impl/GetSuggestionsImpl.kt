package com.mahdiwafy.keyvault.common.usecase.impl

import arrow.optics.Getter
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.parallelSearch
import com.mahdiwafy.keyvault.common.model.AndroidAppMatchPolicy
import com.mahdiwafy.keyvault.common.model.AutofillTarget
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory
import com.mahdiwafy.keyvault.common.model.LinkInfoAndroid
import com.mahdiwafy.keyvault.common.model.LinkInfoPlatform
import com.mahdiwafy.keyvault.common.model.ResolvedAutofillTarget
import com.mahdiwafy.keyvault.common.service.extract.LinkInfoExtractor
import com.mahdiwafy.keyvault.common.usecase.CipherUrlCheck
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.GetSuggestions
import com.mahdiwafy.keyvault.common.usecase.GetUrlBlocks
import com.mahdiwafy.keyvault.common.usecase.blocksFill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first

class GetSuggestionsImpl(
    // Only Android supplies installed app labels and signing certificates.
    private val androidExtractors: List<LinkInfoExtractor<LinkInfoPlatform.Android, LinkInfoAndroid>> = emptyList(),
    private val getAutofillDefaultMatchDetection: GetAutofillDefaultMatchDetection,
    private val getUrlBlocks: GetUrlBlocks,
    private val cipherUrlCheck: CipherUrlCheck,
) : GetSuggestions<Any?> {

    override fun invoke(
        ciphers: List<Any?>,
        getter: Getter<Any?, DSecret>,
        target: AutofillTarget,
        equivalentDomainsBuilderFactory: EquivalentDomainsBuilderFactory,
    ): IO<List<Any?>> = ioEffect(Dispatchers.Default) {
        val resolved = ResolvedAutofillTarget(target)
        if (ciphers.isEmpty() || !resolved.canSuggest) return@ioEffect emptyList()

        val website = resolved.website?.let(::WebsiteMatchTarget)
        val application = if (resolved.loginRequested) resolved.resolveApplication() else null
        val domains = equivalentDomainsBuilderFactory.build()
        val defaultMode = getAutofillDefaultMatchDetection().first()
        val rules = getUrlBlocks().first()
            .filter { it.blocksFill }
            .map { DSecret.Uri(it.uri, it.mode.matchType) }
        val urlCheck = website?.let { cipherUrlCheck.forRepeatedChecks(it.host) } ?: cipherUrlCheck
        val accountIds = ciphers.mapTo(mutableSetOf()) {
            currentCoroutineContext().ensureActive()
            getter.get(it).accountId
        }
        val matchers = accountIds.associateWith { accountId ->
            val urls = AutofillUrlMatcher(
                cipherUrlCheck = urlCheck,
                defaultMatchDetection = defaultMode,
                equivalentDomains = domains.getAndCache(accountId),
                androidRequest = resolved.requestingApp != null,
            )
            // A blocked app or site rules out all fallbacks for this account.
            val blocked = rules.any { rule ->
                (resolved.requestingApp != null && urls.matches(rule, resolved.requestingApp.uri)) ||
                    (website != null && urls.matches(rule, website.blockUri))
            }
            if (blocked) return@associateWith null

            AutofillSuggestionMatcher(
                target = resolved,
                website = website,
                application = application,
                urls = urls,
            )
        }

        if (matchers.values.all { it == null }) return@ioEffect emptyList()

        val candidates = ciphers.parallelSearch { wrapper ->
            currentCoroutineContext().ensureActive()
            val cipher = getter.get(wrapper)
            val match = matchers[cipher.accountId]?.match(cipher) ?: return@parallelSearch null
            AutofillScorer.score(match, cipher, target.hints) to wrapper
        }
        AutofillRanker.rank(candidates)
    }

    private suspend fun ResolvedAutofillTarget.resolveApplication(): AndroidMatchTarget? =
        application?.let { link ->
            val info = androidExtractors.firstNotNullOfOrNull { extractor ->
                if (extractor.from == LinkInfoPlatform.Android::class && extractor.handles(link)) {
                    extractor.extractInfo(link).attempt().bind().getOrNull()
                } else {
                    null
                }
            } as? LinkInfoAndroid.Installed
            AndroidMatchTarget(
                link = link,
                appName = info?.label,
                signingCertificates = info?.signingCertificates,
                allowFuzzyMatch = appMatchPolicy == AndroidAppMatchPolicy.ExplicitAndFuzzy,
            )
        }
}
