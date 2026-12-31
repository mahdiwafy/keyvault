package com.mahdiwafy.keyvault.ipctestclient

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mahdiwafy.keyvault.ipctestclient.ipc.IpcProviders
import com.mahdiwafy.keyvault.ipctestclient.ipc.OpenPgpOperation
import com.mahdiwafy.keyvault.ipctestclient.ipc.OpenPgpRequestSpec
import com.mahdiwafy.keyvault.ipctestclient.ipc.interactionPendingIntent
import com.mahdiwafy.keyvault.ipctestclient.support.ApprovalRobot
import com.mahdiwafy.keyvault.ipctestclient.support.KeyVaultProviderRule
import com.mahdiwafy.keyvault.ipctestclient.support.requireOpenPgpSuccess
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.openintents.openpgp.util.OpenPgpApi

@RunWith(AndroidJUnit4::class)
class OpenPgpDiscoveryTest {
    @get:Rule
    val provider = KeyVaultProviderRule()

    @Test
    fun exactlyOneKeyVaultOpenPgpServiceIsPublished() {
        val services = IpcProviders
            .resolveAll(provider.context, IpcProviders.OPENPGP_SERVICE_ACTION)
            .filter {
                it.component.packageName.startsWith(IpcProviders.KEYVAULT_PACKAGE_PREFIX)
            }
        assumeTrue(
            "The OpenPGP provider is not published; enable it in KeyVault.",
            services.isNotEmpty(),
        )
        assertEquals(
            "More than one KeyVault build answers the OpenPGP action: $services",
            1,
            services.size,
        )
    }

    /**
     * The v1 interface has no output pipe and no per-request caller
     * attribution, so publishing it would give any app a way around the
     * approval flow.
     */
    @Test
    fun legacyOpenPgpServiceIsNotPublished() {
        val services = IpcProviders
            .resolveAll(provider.context, IpcProviders.LEGACY_OPENPGP_SERVICE_ACTION)
            .filter {
                it.component.packageName.startsWith(IpcProviders.KEYVAULT_PACKAGE_PREFIX)
            }
        assertTrue("KeyVault must not publish IOpenPgpService v1: $services", services.isEmpty())
    }

    @Test
    fun checkPermissionSucceedsThroughTheApprovalRetry() {
        provider
            .openPgpRunner()
            .run(OpenPgpRequestSpec(OpenPgpOperation.CHECK_PERMISSION))
            .requireOpenPgpSuccess()
    }

    /**
     * K-9 Mail issues a brand new request after an approval instead of
     * replaying the approved intent and its one-shot token, so registration has
     * to be committed when the user approves. Anything else loops forever.
     */
    @Test
    fun registrationSurvivesAFreshRequestInsteadOfAReplay() {
        val runner = provider.openPgpRunner()
        val spec = OpenPgpRequestSpec(OpenPgpOperation.CHECK_PERMISSION)
        val first = runner.runOnce(spec)
        first.legs
            .first()
            .interactionPendingIntent(OpenPgpApi.RESULT_INTENT)
            ?.let { provider.robot().perform(it, ApprovalRobot.Action.APPROVE) }
        runner.runOnce(spec).requireOpenPgpSuccess()
    }
}
