package com.mahdiwafy.keyvault.feature.yubikey

import com.mahdiwafy.keyvault.build.BuildKonfig
import com.mahdiwafy.keyvault.common.exception.FlatpakDeviceAccessException
import com.mahdiwafy.keyvault.common.exception.Readable
import com.mahdiwafy.keyvault.common.exception.YubiKeyAuthCanceledException
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.usecase.EnableYubiKeyUnlock
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyFailure
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyOperation.Kind
import kotlinx.coroutines.CancellationException

class YubiKeyEnrollmentError private constructor(
    val slot: Int,
    val title: TextHolder,
    val text: TextHolder,
    val details: String,
    val retryWithExistingSlot: Boolean,
) {
    companion object {
        fun from(
            error: Throwable,
            operation: Kind,
            slot: Int,
            platform: Platform = CurrentPlatform,
        ): YubiKeyEnrollmentError? {
            if (error is YubiKeyAuthCanceledException || error is CancellationException) return null
            val readable = error as? Readable
            val code = when (error) {
                is YubiKeyDeviceException -> error.failure.name
                is FlatpakDeviceAccessException -> "FLATPAK_DEVICE_ACCESS"
                else -> "UNKNOWN"
            }
            return YubiKeyEnrollmentError(
                slot = slot,
                title = readable?.title ?: TextHolder.Res(Res.string.yubikey_error_title),
                text = if (error is YubiKeyDeviceException && error.failure == YubiKeyFailure.NOT_CONFIGURED) {
                    TextHolder.Res(Res.string.yubikey_error_unconfigured)
                } else {
                    readable?.text ?: TextHolder.Res(Res.string.yubikey_error_internal)
                },
                details = diagnostics(code, operation.name, slot, platform),
                retryWithExistingSlot = operation == Kind.ChallengeResponse,
            )
        }

        internal fun saveFailed(slot: Int, provisioned: Boolean) = YubiKeyEnrollmentError(
            slot = slot,
            title = TextHolder.Res(Res.string.yubikey_error_save),
            text = TextHolder.Res(
                if (provisioned) Res.string.yubikey_error_save_after_write else Res.string.yubikey_error_save_text,
            ),
            details = diagnostics("SAVE_FAILED", "Save", slot, CurrentPlatform),
            retryWithExistingSlot = true,
        )

        // Allowlist only. Never copy the exception, its cause, device paths or operation data.
        private fun diagnostics(code: String, operation: String, slot: Int, platform: Platform) = buildString {
            appendLine("Error: $code")
            appendLine("Operation: $operation")
            appendLine("Slot: $slot")
            appendLine("Platform: ${platform.diagnosticName()}")
            append("Version: ${BuildKonfig.versionName}-${BuildKonfig.versionCode}")
            append(".${BuildKonfig.buildType.lowercase()}")
        }
    }
}

/** A verified slot can be challenged again without storing the response or programming the key again. */
suspend fun EnableYubiKeyUnlock.saveEnrollment(
    slot: Int,
    challenge: ByteArray,
    response: ByteArray,
    provisioned: Boolean,
): YubiKeyEnrollmentError? = invoke(slot, challenge, response).attempt().bind().fold(
    ifLeft = { YubiKeyEnrollmentError.saveFailed(slot, provisioned) },
    ifRight = { null },
)

private fun Platform.diagnosticName() = when (this) {
    is Platform.Desktop.Linux -> if (isFlatpak) "Linux (Flatpak)" else "Linux"
    is Platform.Desktop.MacOS -> "macOS"
    Platform.Desktop.Windows -> "Windows"
    Platform.Desktop.Other -> "Desktop"
    is Platform.Mobile.Android -> "Android"
    is Platform.Mobile.Ios -> "iOS"
}
