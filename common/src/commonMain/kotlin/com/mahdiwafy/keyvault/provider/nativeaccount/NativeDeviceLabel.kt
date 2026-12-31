package com.mahdiwafy.keyvault.provider.nativeaccount

import com.mahdiwafy.keyvault.feature.p2psync.model.DeviceRecordRules
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.provider.keyvault.keyvaultPlatformName

/** The name and platform recorded for this device when creating or joining a vault. */
internal class NativeDeviceLabel(name: String?) {
    val label = name?.trim()?.takeIf(DeviceRecordRules::isValidLabel)
    val platform = CurrentPlatform.keyvaultPlatformName()
}
