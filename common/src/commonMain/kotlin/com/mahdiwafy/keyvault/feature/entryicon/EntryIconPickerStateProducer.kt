package com.mahdiwafy.keyvault.feature.entryicon

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import kotlinx.coroutines.flow.flowOf

@Composable
internal fun produceEntryIconPickerState(
    route: EntryIconPickerRoute,
    transmitter: RouteResultTransmitter<EntryIconResult>,
): EntryIconPickerState? = produceScreenState(
    key = "entry_icon_picker",
    initial = null,
) {
    fun select(result: EntryIconResult) {
        navigatePopSelf()
        transmitter(result)
    }
    flowOf(
        EntryIconPickerState(
            selected = route.selected,
            image = route.image,
            images = route.images,
            onChooseImage = { select(EntryIconResult.ChooseImage) },
            onSelectImage = { select(EntryIconResult.Image(it)) },
            onSelect = { select(EntryIconResult.Predefined(it)) },
            onDismiss = { navigatePopSelf() },
        ),
    )
}
