package com.mahdiwafy.keyvault.feature.colorpicker

import com.mahdiwafy.keyvault.common.model.ArgbColor

sealed interface ColorPickerResult {
    data object Deny : ColorPickerResult

    data class Confirm(
        val color: ArgbColor,
    ) : ColorPickerResult
}
