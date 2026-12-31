package com.mahdiwafy.keyvault.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.ui.icons.custom.Numeric
import com.mahdiwafy.keyvault.ui.icons.custom.Symbol
import com.mahdiwafy.keyvault.ui.icons.custom.FormatLetterCaseLower
import com.mahdiwafy.keyvault.ui.icons.custom.FormatLetterCaseUpper
import com.mahdiwafy.keyvault.ui.icons.custom.TwoFactorAuthentication
import kotlin.collections.List as ____KtList

public object KeyVaultIcons

private var __AllIcons: ____KtList<ImageVector>? = null

public val KeyVaultIcons.AllIcons: ____KtList<ImageVector>
    get() {
        if (__AllIcons != null) {
            return __AllIcons!!
        }
        __AllIcons = listOf(
            FormatLetterCaseUpper,
            Symbol,
            FormatLetterCaseLower,
            Numeric,
            TwoFactorAuthentication,
        )
        return __AllIcons!!
    }
