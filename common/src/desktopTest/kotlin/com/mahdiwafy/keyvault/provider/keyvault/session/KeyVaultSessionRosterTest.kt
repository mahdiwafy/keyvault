package com.mahdiwafy.keyvault.provider.keyvault.session

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.DAppLinkState
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.feature.p2psync.roster.RosterActivity
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.LeaveKeyVaultGroupImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutKeyVaultDeviceLabelImpl
import com.mahdiwafy.keyvault.provider.keyvault.P2pMembershipStore
import com.mahdiwafy.keyvault.provider.keyvault.applink.TEST_MASTER_PASSWORD
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Roster changes a device makes about itself reach the devices its live session is
 * connected to: a new name, and leaving the link.
 */
class KeyVaultSessionRosterTest {
    @Test
    fun `a device renames itself and the other device shows the new name`() = realTime {
        KeyVaultSessionTestGroup(size = 2).use { group ->
            val (a, b) = group.devices
            a.startLive()
            b.startLive()
            awaitConnected(a, b)

            val putLabel = PutKeyVaultDeviceLabelImpl(
                db = b.dbManager,
                membershipStore = P2pMembershipStore(b.dbManager),
                crypto = b.crypto,
                queueSync = b.app.components.hosts,
                windowCoroutineScope = b.windowScope,
            )
            putLabel(P2pGroupId.AppLink, "Work phone").bind()

            val self = b.deviceId
            eventually { a.roster().devices.singleOrNull { it.id == self }?.label == "Work phone" }
            val record = b.roster().devices.single { it.id == self }
            assertEquals(record, a.roster().devices.single { it.id == self })
        }
    }

    /**
     * A third member stays offline; the connected device still learns the departure.
     */
    @Test
    fun `a device that leaves is removed on the connected device`() = realTime {
        KeyVaultSessionTestGroup(size = 3).use { group ->
            val (a, b) = group.devices
            a.startLive()
            b.startLive()
            awaitConnected(a, b)

            val dissolved = mutableListOf<P2pGroupId>()
            val leave = LeaveKeyVaultGroupImpl(
                db = b.dbManager,
                crypto = b.crypto,
                authorityKeys = testAuthorityKeys,
                dissolve = { groupId ->
                    dissolved += groupId
                    b.app.service.dissolve()
                },
                retainLive = b.registry::retainForPublication,
            )
            leave(P2pGroupId.AppLink, TEST_MASTER_PASSWORD).bind()
            assertEquals(listOf(P2pGroupId.AppLink), dissolved)
            assertEquals(DAppLinkState.NotLinked, b.state())

            val self = b.deviceId
            eventually { !RosterActivity(a.roster(), a.crypto::sha256).isActive(self) }
            awaitStatus(a) { self !in it.peers }
        }
    }
}
