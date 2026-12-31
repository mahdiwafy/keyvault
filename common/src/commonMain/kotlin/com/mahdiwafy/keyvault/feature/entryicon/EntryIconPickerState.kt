package com.mahdiwafy.keyvault.feature.entryicon

import com.mahdiwafy.keyvault.common.model.icon.EntryImage
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassIcon

internal data class EntryIconPickerState(
    val selected: KeePassIcon,
    val onSelect: (KeePassIcon) -> Unit,
    val onDismiss: () -> Unit,
    val image: EntryImage? = null,
    val images: List<EntryImage> = emptyList(),
    val onSelectImage: (EntryImage) -> Unit = {},
    val onChooseImage: () -> Unit = {},
)
