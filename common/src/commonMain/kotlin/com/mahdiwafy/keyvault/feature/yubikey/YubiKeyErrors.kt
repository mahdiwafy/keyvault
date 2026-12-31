package com.mahdiwafy.keyvault.feature.yubikey

import com.mahdiwafy.keyvault.common.exception.Readable
import com.mahdiwafy.keyvault.common.exception.YubiKeyAuthCanceledException
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyException
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyFailure
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyOperation.Kind
import kotlinx.coroutines.CancellationException

fun Throwable.asYubiKeyAppException(operation: Kind): Throwable = when {
    this is Readable || this is YubiKeyAuthCanceledException || this is CancellationException -> this
    this !is YubiKeyException -> YubiKeyDeviceException(YubiKeyFailure.INTERNAL, operation)
    failure == YubiKeyFailure.CANCELED -> YubiKeyAuthCanceledException()
    else -> YubiKeyDeviceException(failure, operation)
}

class YubiKeyDeviceException internal constructor(
    val failure: YubiKeyFailure,
    val operation: Kind,
    platform: Platform = CurrentPlatform,
) : RuntimeException("YubiKey $operation failed: $failure"), Readable {
    override val title = TextHolder.Res(
        when (operation) {
            Kind.Inspect -> Res.string.yubikey_error_inspect
            Kind.Provision -> Res.string.yubikey_error_provision
            Kind.ChallengeResponse -> Res.string.yubikey_error_challenge
        },
    )

    override val text = TextHolder.Res(
        when (failure) {
            YubiKeyFailure.PERMISSION_DENIED -> if (platform is Platform.Desktop.Linux) {
                Res.string.yubikey_error_permission_linux
            } else {
                Res.string.yubikey_error_permission
            }
            YubiKeyFailure.OPEN_FAILED -> Res.string.yubikey_error_open
            YubiKeyFailure.IO -> Res.string.yubikey_error_io
            YubiKeyFailure.TIMEOUT -> Res.string.yubikey_error_timeout
            YubiKeyFailure.PROTOCOL -> Res.string.yubikey_error_protocol
            YubiKeyFailure.UNSUPPORTED -> Res.string.yubikey_unlock_error_unsupported_text
            YubiKeyFailure.NOT_CONFIGURED -> if (operation == Kind.ChallengeResponse) {
                Res.string.yubikey_unlock_error_unconfigured
            } else {
                Res.string.yubikey_error_unconfigured
            }
            YubiKeyFailure.CONFIRMATION_REQUIRED -> Res.string.yubikey_error_confirmation
            YubiKeyFailure.REJECTED -> if (operation == Kind.Provision) {
                Res.string.yubikey_error_provision_rejected
            } else {
                Res.string.yubikey_error_rejected
            }
            YubiKeyFailure.NO_DEVICE -> Res.string.yubikey_error_no_device
            YubiKeyFailure.MULTIPLE_DEVICES -> Res.string.yubikey_error_multiple_devices
            YubiKeyFailure.BUSY -> Res.string.yubikey_error_busy
            YubiKeyFailure.INVALID_ARGUMENT, YubiKeyFailure.INTERNAL -> Res.string.yubikey_error_internal
            YubiKeyFailure.CANCELED -> error("Cancellation is handled before displaying a device error")
        },
    )
}
