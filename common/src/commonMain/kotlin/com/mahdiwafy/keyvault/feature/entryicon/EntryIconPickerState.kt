package com.mahdiwafy.keyvault.feature.entryicon

import com.mahdiwafy.keyvault.common.model.icon.EntryImage
import com.mahdiwafy.keyvault.core.store.bitwarden.VaultEntryIcon

internal data class EntryIconPickerState(
    val selected: VaultEntryIcon,
    val onSelect: (VaultEntryIcon) -> Unit,
    val onDismiss: () -> Unit,
    val image: EntryImage? = null,
    val images: List<EntryImage> = emptyList(),
    val onSelectImage: (EntryImage) -> Unit = {},
    val onChooseImage: () -> Unit = {},
)
