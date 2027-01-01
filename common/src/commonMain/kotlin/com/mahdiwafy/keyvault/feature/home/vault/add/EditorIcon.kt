package com.mahdiwafy.keyvault.feature.home.vault.add

import app.cash.sqldelight.coroutines.asFlow
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.icon.EntryImage
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.core.store.bitwarden.VaultEntryIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable
internal data class EditorIcon(
    val fallback: VaultEntryIcon,
    val image: EntryImage? = null,
)

internal fun DSecret?.editorIcon() = EditorIcon(
    fallback = this?.customIcon ?: VaultEntryIcon.Key,
    image = this?.iconImage?.takeUnless { it == EntryImage.None },
)

internal suspend fun entryImageCatalog(
    vault: VaultDatabaseManager,
    ciphers: Flow<List<DSecret>>,
    account: Flow<String?>,
): Flow<List<EntryImage>> {
    val catalog = vault.get().bind().entryIconQueries.previews(EntryImage::preview)
        .asFlow().map { it.executeAsList() }
    return combine(catalog, ciphers, account) { icons, items, accountId ->
        val native = icons.filter { it.reference?.accountId == accountId }
        val inline = items.filter { it.accountId == accountId }
            .mapNotNull { it.iconImage?.takeIf(EntryImage::isInline) }
        (native + inline).distinctBy { it.png }
    }.distinctUntilChanged().flowOn(Dispatchers.Default)
}
