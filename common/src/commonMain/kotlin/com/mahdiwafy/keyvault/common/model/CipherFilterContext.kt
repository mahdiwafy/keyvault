package com.mahdiwafy.keyvault.common.model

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
import com.mahdiwafy.keyvault.common.usecase.GetPasskeys
import com.mahdiwafy.keyvault.common.usecase.GetTwoFa
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerAlerts

/** The vault services used to evaluate filters, independent of the DI container. */
class CipherFilterContext(
    val cipherSshKeyWeakCheck: CipherSshKeyWeakCheck,
    val checkPasswordSetLeak: CheckPasswordSetLeak,
    val getAutofillDefaultMatchDetection: GetAutofillDefaultMatchDetection,
    val cipherBreachCheck: CipherBreachCheck,
    val equivalentDomainsBuilderFactory: EquivalentDomainsBuilderFactory,
    val getBreaches: GetBreaches,
    val cipherIncompleteCheck: CipherIncompleteCheck,
    val cipherExpiringCheck: CipherExpiringCheck,
    val cipherUnsecureUrlCheck: CipherUnsecureUrlCheck,
    val tldService: TldService,
    val getTwoFa: GetTwoFa,
    val getPasskeys: GetPasskeys,
    val cipherUrlDuplicateCheck: CipherUrlDuplicateCheck,
    val cipherUrlBroadCheck: CipherUrlBroadCheck,
    val getWatchtowerAlerts: GetWatchtowerAlerts,
    val getCheckPinPasswords: GetCheckPinPasswords,
)
