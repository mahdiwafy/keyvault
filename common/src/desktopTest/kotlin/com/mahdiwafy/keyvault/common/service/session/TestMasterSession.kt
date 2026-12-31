package com.mahdiwafy.keyvault.common.service.session

import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.vault.testVaultSession
import kotlin.time.Clock

/** [MasterSession.Key.Authenticated] means the user just unlocked; persisted means restored. */
internal fun testMasterSessionKey(
    origin: MasterSession.Key.Origin = MasterSession.Key.Authenticated,
) = MasterSession.Key(
    masterKey = MasterKey(MasterKdfVersion.V1, byteArrayOf(1)),
    session = testVaultSession {},
    origin = origin,
    createdAt = Clock.System.now(),
)
