package com.mahdiwafy.keyvault.feature.webdav

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.WebDavLocation
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter

data class WebDavSettingsRoute(
    val args: Args = Args(),
) : RouteForResult<WebDavSettingsResult> {
    data class Args(
        val url: String = "",
        val username: String = "",
        val password: String = "",
        val purpose: Purpose = Purpose.Collection,
        val keePassMode: KeePassMode = KeePassMode.Open,
        /** Defer write probes until the repository has been confirmed. */
        val forBackupEnrollment: Boolean = false,
    )

    enum class Purpose {
        Collection,
        KeePassDatabase,
    }

    enum class KeePassMode {
        Open,
        Create,
    }

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<WebDavSettingsResult>,
    ) {
        WebDavSettingsScreen(
            route = this,
            transmitter = transmitter,
        )
    }
}

data class WebDavSettingsResult(
    val location: WebDavLocation,
) {
    val url: String get() = location.url
    val username: String? get() = location.credentials?.username
    val password: String? get() = location.credentials?.password?.value
}
