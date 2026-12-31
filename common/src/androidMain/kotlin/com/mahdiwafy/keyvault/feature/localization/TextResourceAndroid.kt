package com.mahdiwafy.keyvault.feature.localization

import android.content.Context
import com.mahdiwafy.keyvault.platform.LeContext

suspend fun textResource(text: TextHolder, context: Context): String =
    textResource(text, LeContext(context))
