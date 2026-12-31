package com.mahdiwafy.keyvault.feature.yubikey

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyActivityProtocol
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyOperation
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyResult

internal class YubiKeyActivityContract : ActivityResultContract<YubiKeyOperation, Result<YubiKeyResult>>() {
    override fun createIntent(context: Context, input: YubiKeyOperation): Intent =
        YubiKeyActivityProtocol.createIntent(context, input)

    override fun parseResult(resultCode: Int, intent: Intent?): Result<YubiKeyResult> =
        YubiKeyActivityProtocol.parseResult(resultCode, intent)
}
