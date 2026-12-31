package com.mahdiwafy.keyvault.android.util

import android.content.Intent

fun Intent.putExtraUnlessBlank(
    key: String,
    value: String?,
) {
    if (value.isNullOrBlank()) return
    putExtra(key, value)
}
