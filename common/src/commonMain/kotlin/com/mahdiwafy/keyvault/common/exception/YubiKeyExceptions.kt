package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.yubikey_unlock_error_failed_text
import com.mahdiwafy.keyvault.res.yubikey_unlock_error_failed_title

class YubiKeyAuthCanceledException : RuntimeException()

class YubiKeyUnlockDecryptException(
    cause: Throwable,
) : RuntimeException("Failed to restore the vault key from the YubiKey protector.", cause), Readable {
    override val title = TextHolder.Res(Res.string.yubikey_unlock_error_failed_title)
    override val text = TextHolder.Res(Res.string.yubikey_unlock_error_failed_text)
}
