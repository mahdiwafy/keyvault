package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.common.model.icon.EntryImage
import com.mahdiwafy.keyvault.core.store.bitwarden.VaultEntryIcon
import com.mahdiwafy.keyvault.feature.entryicon.EntryIconPickerRoute
import com.mahdiwafy.keyvault.feature.entryicon.EntryIconResult
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerIntent
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.platform.icon.readIconPng
import com.mahdiwafy.keyvault.provider.bitwarden.codec.transport.BitwardenIconImageCodec
import com.mahdiwafy.keyvault.res.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

internal suspend fun VaultPage.iconPicker(): Flow<AddState.IconPicker> {
    val catalog = entryImageCatalog(dependencies.iconVault, dependencies.getCiphers(), owner.map { it.accountId })
    val selectIcon: (VaultEntryIcon) -> Unit = { icon ->
        if (form.isCurrent(fields)) form.icon.value = EditorIcon(icon)
    }
    val selectImage: (EntryImage) -> Unit = { image ->
        if (form.isCurrent(fields)) form.icon.value = form.icon.value.copy(image = image)
    }
    val chooseImage = { chooseIconImage(selectImage) }
    return combine(form.icon, catalog) { selected, available ->
        val images = (listOfNotNull(selected.image?.takeIf { it.png != null }) + available).distinctBy { it.png }
        AddState.IconPicker(
            selected = selected.fallback,
            onOpen = {
                val picker = EntryIconPickerRoute(selected.fallback, selected.image, images)
                val route = registerRouteResultReceiver(picker) { result ->
                    when (result) {
                        EntryIconResult.ChooseImage -> chooseImage()
                        is EntryIconResult.Image -> selectImage(result.image)
                        is EntryIconResult.Predefined -> selectIcon(result.icon)
                    }
                }
                fields.navigate(NavigationIntent.NavigateToRoute(route))
            },
            onSelect = selectIcon,
            image = selected.image,
            images = images,
            onSelectImage = selectImage,
            onChooseImage = chooseImage,
        )
    }
}

private fun VaultPage.chooseIconImage(selectImage: (EntryImage) -> Unit) {
    if (!form.isCurrent(fields)) return
    filePickerEvents.emit(
        FilePickerIntent.OpenDocument(mimeTypes = FilePickerIntent.mimeTypesIcon) { info ->
            if (info == null || !form.isCurrent(fields)) return@OpenDocument
            if (!form.iconBusy.compareAndSet(false, true)) return@OpenDocument
            fields.screenScope.launch {
                val image = dependencies.fileService.readIconPng(info)?.let { EntryImage(png = it) }
                if (image != null) selectImage(image) else showIconError(Res.string.entry_icon_invalid_image)
            }.invokeOnCompletion { form.iconBusy.value = false }
        },
    )
}

internal fun VaultPage.canStoreIcon(request: CreateRequest): Boolean {
    val account = accounts.value.firstOrNull { it.id.id == request.ownership2?.accountId }
    if (account?.type == AccountType.BITWARDEN &&
        form.icon.value.image?.png != null &&
        request.fields.any { it.name == BitwardenIconImageCodec.NAME }
    ) {
        showIconError(Res.string.entry_icon_conflict)
        return false
    }
    return true
}

private fun VaultPage.showIconError(resource: StringResource) {
    fields.screenScope.launch {
        dependencies.showMessage.copy(ToastMessage(type = ToastMessage.Type.ERROR, title = fields.translate(resource)))
    }
}
