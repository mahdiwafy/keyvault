package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.usecase.GetDefaultDeviceLabel
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.firstDeviceLabel
import com.mahdiwafy.keyvault.platform.platformDeviceLabel
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_device_name_default_android
import com.mahdiwafy.keyvault.res.app_link_device_name_default_desktop
import com.mahdiwafy.keyvault.res.app_link_device_name_default_ios
import com.mahdiwafy.keyvault.res.app_link_device_name_default_macos
import com.mahdiwafy.keyvault.res.app_link_device_name_default_wear
import org.jetbrains.compose.resources.StringResource

class GetDefaultDeviceLabelImpl(
    private val context: LeContext,
) : GetDefaultDeviceLabel {
    override fun invoke(): IO<String> = ioEffect {
        firstDeviceLabel({ platformDeviceLabel(context) })
            ?: textResource(CurrentPlatform.defaultDeviceLabelRes(), context)
    }
}

internal fun Platform.defaultDeviceLabelRes(): StringResource = when (this) {
    is Platform.Mobile.Android -> if (isWatch) {
        Res.string.app_link_device_name_default_wear
    } else {
        Res.string.app_link_device_name_default_android
    }

    is Platform.Mobile.Ios -> Res.string.app_link_device_name_default_ios
    is Platform.Desktop.MacOS -> Res.string.app_link_device_name_default_macos
    is Platform.Desktop.Linux,
    is Platform.Desktop.Windows,
    is Platform.Desktop.Other,
    -> Res.string.app_link_device_name_default_desktop
}
