package com.mahdiwafy.keyvault.feature.auth.nativeaccount.icon

import com.mahdiwafy.keyvault.common.model.icon.AccountIcons
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerIntent
import kotlinx.coroutines.flow.Flow

internal enum class IconAudience { Personal, Shared }

internal class NativeIconState(
    val icons: AccountIcons,
    /** This person owns the shared vault. False in a private vault, which has no shared icon. */
    val owner: Boolean,
    val pending: IconAudience?,
    val busy: Boolean,
    val picker: Flow<FilePickerIntent<*>>,
    val choose: (IconAudience) -> Unit,
    val remove: (IconAudience) -> Unit,
    val save: (() -> Unit)?,
    val cancel: () -> Unit,
)
