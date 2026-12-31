package com.mahdiwafy.keyvault.feature.authrequest

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.keyvaultPlatformIcon

internal fun AuthRequestDeviceKind.icon(): ImageVector = when (this) {
    AuthRequestDeviceKind.CLI -> Icons.Outlined.Terminal
    AuthRequestDeviceKind.EXTENSION -> Icons.Outlined.Extension
    AuthRequestDeviceKind.ANDROID -> keyvaultPlatformIcon("android")
    AuthRequestDeviceKind.IOS -> keyvaultPlatformIcon("ios")
    AuthRequestDeviceKind.MACOS -> keyvaultPlatformIcon("macos")
    AuthRequestDeviceKind.WINDOWS -> keyvaultPlatformIcon("windows")
    AuthRequestDeviceKind.LINUX -> keyvaultPlatformIcon("linux")
    AuthRequestDeviceKind.BROWSER -> Icons.Outlined.Language
    AuthRequestDeviceKind.OTHER -> Icons.Outlined.Devices
}
