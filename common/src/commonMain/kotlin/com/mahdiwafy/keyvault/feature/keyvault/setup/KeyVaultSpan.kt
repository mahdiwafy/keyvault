package com.mahdiwafy.keyvault.feature.keyvault.setup

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

fun keyvaultSpan() =
    buildAnnotatedString {
        withStyle(
            style = SpanStyle(
                fontWeight = FontWeight.Bold,
            ),
        ) {
            append("Key")
        }
        append("Vault")
    }
