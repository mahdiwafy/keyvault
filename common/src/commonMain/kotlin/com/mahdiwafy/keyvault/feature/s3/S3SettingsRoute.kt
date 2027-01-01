package com.mahdiwafy.keyvault.feature.s3

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.S3Location
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter

data class S3SettingsRoute(
    val args: Args = Args(),
) : RouteForResult<S3SettingsResult> {
    data class Args(
        val endpoint: String = "",
        val region: String = "",
        val bucket: String = "",
        val path: String = "",
        val accessKeyId: String = "",
        val secretAccessKey: String = "",
        val pathStyle: Boolean = true,
        val purpose: Purpose = Purpose.Prefix,
        /** Defer write probes until the repository has been confirmed. */
        val forBackupEnrollment: Boolean = false,
    )

    enum class Purpose {
        Prefix,
    }

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<S3SettingsResult>,
    ) {
        S3SettingsScreen(
            route = this,
            transmitter = transmitter,
        )
    }
}

data class S3SettingsResult(
    val location: S3Location,
)
