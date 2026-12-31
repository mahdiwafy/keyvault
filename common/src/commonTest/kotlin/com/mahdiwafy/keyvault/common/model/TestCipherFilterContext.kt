package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryBridge
import com.mahdiwafy.keyvault.common.service.tld.TldService
import com.mahdiwafy.keyvault.common.usecase.CheckPasswordSetLeak
import com.mahdiwafy.keyvault.common.usecase.CipherBreachCheck
import com.mahdiwafy.keyvault.common.usecase.CipherExpiringCheck
import com.mahdiwafy.keyvault.common.usecase.CipherIncompleteCheck
import com.mahdiwafy.keyvault.common.usecase.CipherSshKeyWeakCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUrlBroadCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUrlDuplicateCheck
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.GetBreaches
import com.mahdiwafy.keyvault.common.usecase.GetCheckPinPasswords
import com.mahdiwafy.keyvault.common.usecase.GetEquivalentDomains
import com.mahdiwafy.keyvault.common.usecase.GetPasskeys
import com.mahdiwafy.keyvault.common.usecase.GetTwoFa
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerAlerts
import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachGroup
import com.mahdiwafy.keyvault.keyvault.test.TestGetCheckPinPasswords
import kotlin.time.Instant

/** Pure filters must not resolve unrelated services; tests opt into only the services they use. */
internal fun testCipherFilterContext(
    checkPasswordSetLeak: CheckPasswordSetLeak = object : CheckPasswordSetLeak {
        override fun invoke(request: CheckPasswordSetLeakRequest): Nothing = unusedFilterService()
    },
    cipherSshKeyWeakCheck: CipherSshKeyWeakCheck = object : CipherSshKeyWeakCheck {
        override fun invoke(cipher: DSecret): Nothing = unusedFilterService()
    },
    getAutofillDefaultMatchDetection: GetAutofillDefaultMatchDetection = object : GetAutofillDefaultMatchDetection {
        override fun invoke(): Nothing = unusedFilterService()
    },
    equivalentDomainsBuilderFactory: EquivalentDomainsBuilderFactory = EquivalentDomainsBuilderFactory(
        logRepository = LogRepositoryBridge(emptyList()),
        getEquivalentDomains = object : GetEquivalentDomains {
            override fun invoke(): Nothing = unusedFilterService()
        },
    ),
    cipherUrlBroadCheck: CipherUrlBroadCheck = object : CipherUrlBroadCheck {
        override fun invoke(
            ciphers: List<DSecret>,
            matchType: DSecret.Uri.MatchType,
            equivalentDomains: EquivalentDomainsBuilder,
        ): Nothing = unusedFilterService()
    },
    cipherBreachCheck: CipherBreachCheck = object : CipherBreachCheck {
        override fun invoke(
            cipher: DSecret,
            breaches: HibpBreachGroup,
            matchType: DSecret.Uri.MatchType,
            equivalentDomains: EquivalentDomains,
        ): Nothing = unusedFilterService()
    },
    getBreaches: GetBreaches = object : GetBreaches {
        override fun invoke(forceRefresh: Boolean): Nothing = unusedFilterService()
    },
    getCheckPinPasswords: GetCheckPinPasswords = TestGetCheckPinPasswords(true),
    cipherUrlDuplicateCheck: CipherUrlDuplicateCheck = object : CipherUrlDuplicateCheck {
        override fun invoke(
            first: DSecret.Uri,
            second: DSecret.Uri,
            matchType: DSecret.Uri.MatchType,
            equivalentDomains: EquivalentDomains,
        ): Nothing = unusedFilterService()
    },
) = CipherFilterContext(
    checkPasswordSetLeak = checkPasswordSetLeak,
    cipherSshKeyWeakCheck = cipherSshKeyWeakCheck,
    getAutofillDefaultMatchDetection = getAutofillDefaultMatchDetection,
    equivalentDomainsBuilderFactory = equivalentDomainsBuilderFactory,
    cipherBreachCheck = cipherBreachCheck,
    getBreaches = getBreaches,
    cipherIncompleteCheck = object : CipherIncompleteCheck {
        override fun invoke(cipher: DSecret): Nothing = unusedFilterService()
    },
    cipherExpiringCheck = object : CipherExpiringCheck {
        override fun invoke(cipher: DSecret, now: Instant): Nothing = unusedFilterService()
    },
    cipherUnsecureUrlCheck = object : CipherUnsecureUrlCheck {
        override fun invoke(url: String): Nothing = unusedFilterService()
    },
    tldService = object : TldService {
        override val version: String = "unused"
        override fun getDomainName(host: String): Nothing = unusedFilterService()
    },
    getTwoFa = object : GetTwoFa {
        override fun invoke(): Nothing = unusedFilterService()
    },
    getPasskeys = object : GetPasskeys {
        override fun invoke(): Nothing = unusedFilterService()
    },
    cipherUrlDuplicateCheck = cipherUrlDuplicateCheck,
    cipherUrlBroadCheck = cipherUrlBroadCheck,
    getWatchtowerAlerts = object : GetWatchtowerAlerts {
        override fun invoke(): Nothing = unusedFilterService()
    },
    getCheckPinPasswords = getCheckPinPasswords,
)

private fun unusedFilterService(): Nothing = error("This filter must not use an unrelated service")
