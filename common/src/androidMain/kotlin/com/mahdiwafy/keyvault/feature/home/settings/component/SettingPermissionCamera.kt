package com.mahdiwafy.keyvault.feature.home.settings.component

import android.Manifest
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import com.mahdiwafy.keyvault.feature.qr.ScanQrRouteFactory
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import kotlinx.coroutines.flow.flowOf
import org.koin.core.scope.Scope

actual fun settingPermissionCameraProvider(
    koinScope: Scope,
): SettingComponent = if (koinScope.getOrNull<ScanQrRouteFactory>() != null) {
    settingPermissionCameraProvider2()
} else {
    flowOf(null)
}

@OptIn(ExperimentalPermissionsApi::class)
fun settingPermissionCameraProvider2(): SettingComponent = settingPermissionProvider(
    icon = Icons.Outlined.CameraAlt,
    title = Res.string.pref_item_permission_camera_title,
    text = Res.string.pref_item_permission_camera_text,
    minSdk = Build.VERSION_CODES.M,
    permissionProvider = {
        Manifest.permission.CAMERA
    },
)
