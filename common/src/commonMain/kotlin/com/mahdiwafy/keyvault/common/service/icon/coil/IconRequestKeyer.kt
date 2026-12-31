package com.mahdiwafy.keyvault.common.service.icon.coil

import coil3.key.Keyer
import coil3.request.Options
import com.mahdiwafy.keyvault.feature.favicon.IconRequest
import com.mahdiwafy.keyvault.feature.favicon.toIconKey

class IconRequestKeyer : Keyer<IconRequest> {
    override fun key(
        data: IconRequest,
        options: Options,
    ): String = data.toIconKey()
}
