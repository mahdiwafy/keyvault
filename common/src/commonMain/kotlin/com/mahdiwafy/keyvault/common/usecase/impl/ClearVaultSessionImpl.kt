package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatten
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.LockReason
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.usecase.ClearVaultSession
import com.mahdiwafy.keyvault.common.usecase.PutVaultSession
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.LeContext
import kotlin.time.Clock

class ClearVaultSessionImpl(
    private val context: LeContext,
    private val putVaultSession: PutVaultSession,
) : ClearVaultSession {
    override fun invoke(
        type: LockReason,
        reason: TextHolder,
    ): IO<Unit> = ioEffect {
        val now = Clock.System.now()
        val info = kotlin.run {
            val reasonTranslated = textResource(reason, context)
            MasterSession.Empty.LockInfo(
                timestamp = now,
                type = type,
                reason = reasonTranslated,
            )
        }

        val session = MasterSession.Empty(lockInfo = info)
        putVaultSession(session)
    }.flatten()
}
