package com.mahdiwafy.keyvault.provider.bitwarden.mapper

import com.mahdiwafy.keyvault.common.model.DOrganization
import com.mahdiwafy.keyvault.common.model.ArgbColor
import com.mahdiwafy.keyvault.common.util.RGBToHSL
import com.mahdiwafy.keyvault.common.util.toColorInt
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenOrganization
import com.mahdiwafy.keyvault.common.model.generateAccentColors

fun BitwardenOrganization.toDomain(): DOrganization {
    val accentColor = run {
        val avatarColor = runCatching {
            avatarColor
                ?.toColorInt()
                ?.let(::ArgbColor)
                ?.let { color ->
                    val hsl = FloatArray(3)
                    RGBToHSL(
                        rf = color.red,
                        gf = color.green,
                        bf = color.blue,
                        outHsl = hsl,
                    )
                    generateAccentColors(
                        hue = hsl[0],
                    )
                }
        }.getOrNull()
        avatarColor
            ?: run {
                val colors = generateAccentColors(organizationId)
                colors
            }
    }
    return DOrganization(
        id = organizationId,
        accountId = accountId,
        revisionDate = revisionDate,
        keyBase64 = keyBase64,
        name = name,
        accentColor = accentColor,
        selfHost = selfHost,
    )
}
