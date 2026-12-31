package com.mahdiwafy.keyvault.feature.gpgagent.keyserver.search

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.runtime.Composable
import arrow.core.Either
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.throwIfFatalOrCancellation
import com.mahdiwafy.keyvault.common.model.DGpgKeyserverResult
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.GpgKeyserverConfig
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.SearchGpgPublicKeyRequest
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyMetadataResolver
import com.mahdiwafy.keyvault.common.service.crypto.resolveDownloadedGpgKeyMetadata
import com.mahdiwafy.keyvault.common.service.gpgagent.chunkedGpgFingerprint
import com.mahdiwafy.keyvault.common.service.gpgagent.normalizeGpgFingerprint
import com.mahdiwafy.keyvault.common.service.gpgagent.parseGpgFingerprintUriOrNull
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverConfig
import com.mahdiwafy.keyvault.common.usecase.SearchGpgPublicKey
import com.mahdiwafy.keyvault.feature.home.vault.add.AddRoute
import com.mahdiwafy.keyvault.feature.home.vault.add.LeAddRoute
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.keyboard.searchQueryShortcuts
import com.mahdiwafy.keyvault.feature.search.list.SearchListContent
import com.mahdiwafy.keyvault.feature.search.search.debounceSearch
import com.mahdiwafy.keyvault.feature.search.search.mapListShape
import com.mahdiwafy.keyvault.feature.search.search.searchFilter
import com.mahdiwafy.keyvault.feature.search.search.searchQueryHandle
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import org.koin.compose.currentKoinScope

@Composable
fun produceGpgKeyserverSearchState() = with(currentKoinScope()) {
    produceGpgKeyserverSearchState(
        getGpgKeyserverConfig = get(),
        searchGpgPublicKey = get(),
        gpgKeyMetadataResolver = get(),
    )
}

@Composable
fun produceGpgKeyserverSearchState(
    getGpgKeyserverConfig: GetGpgKeyserverConfig,
    searchGpgPublicKey: SearchGpgPublicKey,
    gpgKeyMetadataResolver: GpgKeyMetadataResolver,
): Loadable<GpgKeyserverSearchState> = produceScreenState(
    key = "gpg_keyserver_search",
    initial = Loadable.Loading,
    args = arrayOf(
        getGpgKeyserverConfig,
        searchGpgPublicKey,
        gpgKeyMetadataResolver,
    ),
) {
    val configFlow = getGpgKeyserverConfig()
        .distinctUntilChanged()
        .shareInScreenScope()
    val copyText = copier()

    val queryHandle = searchQueryHandle("query")
    searchQueryShortcuts(queryHandle)
    val queryFlow = searchFilter(queryHandle)

    val contentFlow = queryHandle.querySink
        .debounceSearch { it.text }
        .mapLatest { cell ->
            // A pasted fingerprint URI is a fingerprint search, like a scanned one.
            val query = cell.text.trim()
                .let { it.parseGpgFingerprintUriOrNull() ?: it }
            val revision = query.hashCode()
            if (query.isEmpty()) {
                val content = SearchListContent<GpgKeyserverSearchState.Item>(
                    revision = revision,
                    items = emptyList(),
                )
                return@mapLatest Either.Right(content)
            }

            searchGpgPublicKey(
                SearchGpgPublicKeyRequest(query = query),
            )
                .attempt()
                .bind()
                .map { results ->
                    SearchListContent(
                        revision = revision,
                        items = results
                            .mapIndexed { index, result ->
                                toItem(
                                    index = index,
                                    result = result,
                                    copyText = copyText,
                                    searchGpgPublicKey = searchGpgPublicKey,
                                    gpgKeyMetadataResolver = gpgKeyMetadataResolver,
                                )
                            }
                            .mapListShape()
                            .toImmutableList(),
                    )
                }
        }

    fun onScanned(text: String) {
        // Only a fingerprint URI becomes the query: any other QR code, bare
        // hex included, may hold a secret, which the search would send to
        // a keyserver.
        val fingerprint = text.parseGpgFingerprintUriOrNull()
        if (fingerprint == null) {
            action {
                message(
                    ToastMessage(
                        type = ToastMessage.Type.ERROR,
                        title = translate(Res.string.gpg_keyserver_search_scan_no_fingerprint_title),
                    ),
                )
            }
            return
        }
        queryHandle.setText(fingerprint)
    }

    combine(
        configFlow,
        contentFlow,
    ) { config, content ->
        Loadable.Ok(
            GpgKeyserverSearchState(
                keyserverUrl = config.url,
                filter = queryFlow,
                content = content,
                onScanned = ::onScanned,
            ),
        )
    }
}

private fun RememberStateFlowScope.toItem(
    index: Int,
    result: DGpgKeyserverResult,
    copyText: CopyText,
    searchGpgPublicKey: SearchGpgPublicKey,
    gpgKeyMetadataResolver: GpgKeyMetadataResolver,
): GpgKeyserverSearchState.Item {
    val fingerprint = result.fingerprint.normalizeGpgFingerprint()
    val title = result.displayTitle()
    val details = listOfNotNull(
        fingerprint.chunkedGpgFingerprint(),
        result.algorithm,
        result.sourceKeyserver,
    )
        .distinct()
        .joinToString(separator = " • ")
    return GpgKeyserverSearchState.Item(
        key = "gpg_keyserver.$fingerprint.$index",
        title = title,
        description = details,
        dropdown = buildContextItems {
            section {
                this += copyText.FlatItemAction(
                    title = Res.string.copy_fingerprint.wrap(),
                    value = fingerprint.takeIf { it.isNotBlank() },
                    type = CopyText.Type.FINGERPRINT,
                )
                this += FlatItemAction(
                    leading = icon(Icons.Outlined.ContentCopy),
                    title = Res.string.copy_public_key.wrap(),
                    type = FlatItemAction.Type.COPY,
                    onClick = onClick {
                        copyPublicKey(
                            result = result,
                            copyText = copyText,
                            searchGpgPublicKey = searchGpgPublicKey,
                        )
                    },
                )
            }
            section {
                this += FlatItemAction(
                    leading = icon(Icons.Outlined.Add),
                    title = Res.string.generator_create_item_with_gpg_key_title.wrap(),
                    onClick = onClick {
                        createGpgKeyItem(
                            result = result,
                            searchGpgPublicKey = searchGpgPublicKey,
                            gpgKeyMetadataResolver = gpgKeyMetadataResolver,
                        )
                    },
                )
            }
        },
        result = result,
    )
}

private fun DGpgKeyserverResult.displayTitle(): String =
    userIds.firstOrNull()
        ?: emails.firstOrNull()
        ?: keyId
        ?: fingerprint.normalizeGpgFingerprint().chunkedGpgFingerprint()

private suspend fun RememberStateFlowScope.withResolvedPublicKey(
    result: DGpgKeyserverResult,
    searchGpgPublicKey: SearchGpgPublicKey,
    block: suspend (String) -> Unit,
) {
    try {
        val publicKeyArmored = resolvePublicKeyArmoredOrNull(
            result = result,
            searchGpgPublicKey = searchGpgPublicKey,
        )
        if (publicKeyArmored == null) {
            message(
                ToastMessage(
                    title = translate(Res.string.gpg_keyserver_search_public_key_not_found_title),
                    type = ToastMessage.Type.ERROR,
                ),
            )
            return
        }

        block(publicKeyArmored)
    } catch (e: Throwable) {
        e.throwIfFatalOrCancellation()
        message(e)
    }
}

private suspend fun RememberStateFlowScope.createGpgKeyItem(
    result: DGpgKeyserverResult,
    searchGpgPublicKey: SearchGpgPublicKey,
    gpgKeyMetadataResolver: GpgKeyMetadataResolver,
) = withResolvedPublicKey(
    result = result,
    searchGpgPublicKey = searchGpgPublicKey,
) { publicKeyArmored ->
    val fingerprint = result.fingerprint.normalizeGpgFingerprint()
    val metadata = gpgKeyMetadataResolver.resolveDownloadedGpgKeyMetadata(
        publicKeyArmored = publicKeyArmored,
        fingerprint = fingerprint,
    )
    val title = result.displayTitle()
    val route = LeAddRoute(
        args = AddRoute.Args(
            type = DSecret.Type.GpgKey,
            name = title,
            gpgKeyValue = DSecret.GpgKey(
                publicKeyArmored = publicKeyArmored,
                fingerprint = fingerprint.takeIf { it.isNotBlank() },
                metadata = metadata,
            ),
        ),
    )
    val intent = NavigationIntent.NavigateToRoute(route)
    navigate(intent)
}

private suspend fun RememberStateFlowScope.copyPublicKey(
    result: DGpgKeyserverResult,
    copyText: CopyText,
    searchGpgPublicKey: SearchGpgPublicKey,
) = withResolvedPublicKey(
    result = result,
    searchGpgPublicKey = searchGpgPublicKey,
) { publicKeyArmored ->
    copyText.copy(
        text = publicKeyArmored,
        hidden = false,
        type = CopyText.Type.PUBLIC_KEY,
    )
}

private suspend fun resolvePublicKeyArmoredOrNull(
    result: DGpgKeyserverResult,
    searchGpgPublicKey: SearchGpgPublicKey,
): String? = result.publicKeyArmored
    ?.takeIf { it.isNotBlank() }
    ?: searchGpgPublicKey(
        SearchGpgPublicKeyRequest(
            query = result.fingerprint,
            mode = SearchGpgPublicKeyRequest.Mode.FINGERPRINT,
            keyserverConfig = result.sourceKeyserverConfig,
            keyserver = result.sourceKeyserver,
        ),
    )
        .bind()
        // The client keeps only the keys with this primary fingerprint.
        .firstOrNull { it.publicKeyArmored?.isNotBlank() == true }
        ?.publicKeyArmored
