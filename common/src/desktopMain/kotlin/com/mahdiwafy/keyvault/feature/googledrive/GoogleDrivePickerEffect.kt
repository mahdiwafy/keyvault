package com.mahdiwafy.keyvault.feature.googledrive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent

@Composable
internal actual fun GoogleDrivePickerEffect(
    picker: GoogleDriveSettingsState.Picker,
) {
    val controller = LocalNavigationController.current
    // The address is unique to each pick, so it opens once.
    LaunchedEffect(picker.url) {
        controller.queue(NavigationIntent.NavigateToBrowser(picker.url))
    }
}
