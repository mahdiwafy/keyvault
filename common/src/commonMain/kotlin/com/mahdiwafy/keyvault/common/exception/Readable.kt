package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.feature.localization.TextHolder

interface Readable {
    val title: TextHolder
    val text: TextHolder? get() = null
}
