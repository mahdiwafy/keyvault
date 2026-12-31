package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.flatten
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.AddUriCipherRequest
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory
import com.mahdiwafy.keyvault.common.usecase.AddUriCipher
import com.mahdiwafy.keyvault.common.usecase.CipherUrlDuplicateCheck
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.isEmpty
import com.mahdiwafy.keyvault.common.util.Browsers
import com.mahdiwafy.keyvault.common.util.PROTOCOL_ANDROID_APP
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.toDomain
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts
import kotlinx.coroutines.flow.first

/**
 * @author Wafy
 */
class AddUriCipherImpl(
    private val modifyCipherById: ModifyCipherById,
    private val getAutofillDefaultMatchDetection: GetAutofillDefaultMatchDetection,
    private val cipherUrlDuplicateCheck: CipherUrlDuplicateCheck,
    private val equivalentDomainsBuilderFactory: EquivalentDomainsBuilderFactory,
) : AddUriCipher {
    companion object {
        private const val TAG = "AddUriCipher.bitwarden"
    }

    override fun invoke(
        request: AddUriCipherRequest,
    ): IO<Boolean> = ioEffect {
        if (request.isEmpty()) {
            return@ioEffect io(false)
        }

        val equivalentDomainsBuilder = equivalentDomainsBuilderFactory.build()
        val defaultMatchDetection = getAutofillDefaultMatchDetection()
            .first()
        modifyCipherById(
            setOf(request.cipherId),
            // The new addresses have no id: each is added.
            parts = CipherParts.Of(CipherPart.LoginUris),
        ) { model ->
            var new = model

            val equivalentDomains = equivalentDomainsBuilder
                .getAndCache(model.accountId)

            val oldUris = model.data_.login?.uris.orEmpty()
            val oldUrisDomain = oldUris
                .map { uri ->
                    uri.toDomain()
                }
            val newUris = autofill1(
                // we do not want to add browsers to
                // list of uris
                applicationId = request.applicationId
                    ?.takeIf {
                        it !in Browsers
                    }
                    ?.takeIf {
                        request.webDomain == null ||
                                request.webView == true
                    },
                webDomain = request.webDomain,
                webScheme = request.webScheme,
            )
                .filter { newUri ->
                    val newUriDomain = newUri.toDomain()
                    oldUrisDomain
                        .none { oldUriDomain ->
                            val isDuplicate = cipherUrlDuplicateCheck(
                                oldUriDomain,
                                newUriDomain,
                                defaultMatchDetection,
                                equivalentDomains,
                            )
                                .attempt()
                                .bind()
                                .isRight { it != null }
                            isDuplicate
                        }
                }
            if (newUris.isEmpty()) {
                return@modifyCipherById new
            }
            new = new.copy(
                data_ = new.data_.copy(
                    login = new.data_.login?.copy(
                        uris = oldUris + newUris,
                    ),
                ),
            )
            new
        }
            // Report that we have actually modified the
            // ciphers.
            .map { changedCipherIds ->
                request.cipherId in changedCipherIds
            }
    }
        .flatten()
        .effectTap { changed ->
            // TODO: Fix me!!!
//            if (changed) {
//                Toast
//                    .makeText(context, "Added the URI to the item", Toast.LENGTH_SHORT)
//                    .show()
//            }
        }
}

fun List<DSecret.Uri>.autofill(
    applicationId: String? = null,
    webDomain: String? = null,
    webScheme: String? = null,
): List<DSecret.Uri> {
    val existingUris = this
        .toMutableList()
    // If the application we autofill for does not
    // exist there, we append it.
    if (applicationId != null) {
        val androidAppUri = "$PROTOCOL_ANDROID_APP$applicationId"
        val androidAppUriExists = existingUris.any { it.uri == androidAppUri }
        if (!androidAppUriExists) {
            existingUris += DSecret.Uri(
                uri = androidAppUri,
            )
        }
    }
    // If the web url we autofill for does not
    // exist there, we append it.
    if (webDomain != null) {
        val webUriExists = existingUris.any { it.uri.contains(webDomain) }
        if (!webUriExists) {
            val webPrefix = webScheme?.let { "$it://" }.orEmpty()
            val webUri = "$webPrefix$webDomain"
            existingUris += DSecret.Uri(
                uri = webUri,
            )
        }
    }

    return existingUris
}

fun autofill1(
    applicationId: String? = null,
    webDomain: String? = null,
    webScheme: String? = null,
): List<BitwardenCipher.Login.Uri> {
    val uris = mutableListOf<BitwardenCipher.Login.Uri>()
    // If the application we autofill for does not
    // exist there, we append it.
    if (applicationId != null) {
        val androidAppUri = "$PROTOCOL_ANDROID_APP$applicationId"
        uris += BitwardenCipher.Login.Uri(
            uri = androidAppUri,
            match = BitwardenCipher.Login.Uri.MatchType.Domain,
        )
    }
    // If the web url we autofill for does not
    // exist there, we append it.
    if (webDomain != null) {
        val webPrefix = webScheme?.let { "$it://" }.orEmpty()
        val webUri = "$webPrefix$webDomain"
        uris += BitwardenCipher.Login.Uri(
            uri = webUri,
            match = null,
        )
    }

    return uris
}
