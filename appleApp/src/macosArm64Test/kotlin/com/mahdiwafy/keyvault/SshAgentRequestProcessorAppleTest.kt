package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.CheckPasswordSetLeakRequest
import com.mahdiwafy.keyvault.common.model.CipherFilterContext
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomains
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilder
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.SshAgentFilter
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCacheConfigState
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.service.agent.CallerAuthorization
import com.mahdiwafy.keyvault.common.service.agent.CallerIdentity
import com.mahdiwafy.keyvault.common.service.logging.LogLevel
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryBridge
import com.mahdiwafy.keyvault.common.service.session.SshAgentSessionAccess
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentMessages
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentPublicKeyRepository
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentPublicKeyRepositoryEmpty
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentPublicKeyRow
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentRequestProcessor.SignDataResult
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentRequestProcessorImpl
import com.mahdiwafy.keyvault.common.service.tld.TldService
import com.mahdiwafy.keyvault.common.service.vault.VaultSessionFactory
import com.mahdiwafy.keyvault.common.usecase.CheckPasswordSetLeak
import com.mahdiwafy.keyvault.common.usecase.CipherBreachCheck
import com.mahdiwafy.keyvault.common.usecase.CipherExpiringCheck
import com.mahdiwafy.keyvault.common.usecase.CipherIncompleteCheck
import com.mahdiwafy.keyvault.common.usecase.CipherSshKeyWeakCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUrlBroadCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUrlDuplicateCheck
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.GetBreaches
import com.mahdiwafy.keyvault.common.usecase.GetCheckPinPasswords
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetEquivalentDomains
import com.mahdiwafy.keyvault.common.usecase.GetPasskeys
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentFilter
import com.mahdiwafy.keyvault.common.usecase.GetTwoFa
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerAlerts
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenService
import com.mahdiwafy.keyvault.di.GlobalModuleCommon
import com.mahdiwafy.keyvault.di.VaultSessionScope
import com.mahdiwafy.keyvault.nativecrypto.NativeCrypto
import com.mahdiwafy.keyvault.nativecrypto.NativeSshKeyType
import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachGroup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration
import kotlin.time.Instant
import org.koin.dsl.koinApplication
import org.koin.dsl.module

/** The shared SSH request processor, as the macOS agent runs it against a native vault session. */
class SshAgentRequestProcessorAppleTest {
    @Test
    fun unchangedKeySignsAndLockedRequestsPromptWithoutReadingTheVault() = runTest {
        val fixture = Fixture(this)
        assertIs<SignDataResult.Success>(fixture.processor.signData(fixture.request))
        assertEquals(1, fixture.approvals)
        assertEquals(2, fixture.cipherReads)
        assertEquals(2, fixture.filterReads)

        fixture.cipherReads = 0
        fixture.filterReads = 0
        assertIs<SignDataResult.Success>(fixture.processor.signData(fixture.request))
        assertEquals(1, fixture.cipherReads)
        assertEquals(1, fixture.filterReads)
        assertEquals(1, fixture.approvals)

        fixture.vault.valueOrNull = MasterSession.Empty()
        fixture.cipherReads = 0
        fixture.filterReads = 0
        // Approving does not unlock the vault, so the request still fails.
        assertIs<SignDataResult.VaultLocked>(fixture.processor.signData(fixture.request))
        assertEquals(2, fixture.approvals)
        assertEquals(0, fixture.cipherReads)
        assertEquals(0, fixture.filterReads)
    }

    private class Fixture(scope: TestScope) {
        private val material = NativeCrypto.ssh.generate(NativeSshKeyType.ED25519)
        private val key = try {
            NativeCrypto.ssh.describe(NativeSshKeyType.ED25519, material.privateKey, material.publicKey)
        } finally {
            material.privateKey.fill(0)
        }
        private val ciphers = listOf(DSecret(
            id = "signer",
            accountId = "account",
            folderId = null,
            organizationId = null,
            collectionIds = emptySet(),
            revisionDate = Instant.parse("2024-01-01T00:00:00Z"),
            createdDate = null,
            archivedDate = null,
            deletedDate = null,
            service = BitwardenService(),
            name = "Signer",
            notes = "",
            favorite = false,
            reprompt = false,
            synced = true,
            type = DSecret.Type.SshKey,
            sshKey = DSecret.SshKey(
                privateKey = key.privateKeyPem,
                publicKey = key.publicKeyOpenSsh,
                fingerprint = key.publicFingerprint,
            ),
        ))
        // A real Koin vault scope, so the processor's session lookups go through the
        // production retirement boundary; only the cipher source is faked.
        private val sessionKoin = koinApplication {
            modules(
                GlobalModuleCommon().module,
                module {
                    scope<VaultSessionScope> {
                        // The empty SSH filter must not use any of these services.
                        scoped<CipherFilterContext> { unusedCipherFilterContext() }
                        scoped<GetCiphers> {
                            object : GetCiphers {
                                override fun invoke(): Flow<List<DSecret>> = flow {
                                    cipherReads++
                                    emit(ciphers)
                                }
                            }
                        }
                    }
                },
            )
        }.koin

        val vault = MutableVaultSession(createSession())
        var cipherReads = 0
        var filterReads = 0
        var approvals = 0
        val request = SshAgentMessages.SignDataRequest(
            publicKey = key.publicKeyOpenSsh,
            data = "data to sign".encodeToByteArray(),
            caller = CallerIdentity(
                uid = 1000,
                gid = 1000,
                processName = "ssh",
                executablePath = "/usr/bin/ssh",
                appName = "Terminal",
                authorization = CallerAuthorization(
                    connectionFingerprint = ByteArray(32) { 1 },
                ),
            ),
        )
        private val config = AgentApprovalCacheConfigState(
            loadApprovalWindow = { Duration.INFINITE },
            loadCachePolicy = { AgentApprovalCachePolicy.Default },
        )
        private val getApprovalWindow = object : GetSshAgentApprovalWindow {
            override fun invoke() = config.approvalWindow()
        }
        private val getApprovalCachePolicy = object : GetSshAgentApprovalCachePolicy {
            override val approvalCacheConfig = config

            override fun invoke() = config.cachePolicy()
        }
        val processor = SshAgentRequestProcessorImpl(
            logRepository = NoOpLogRepository,
            getVaultSession = vault,
            sessionAccess = sessionKoin.get<SshAgentSessionAccess>(),
            getSshAgentApprovalWindow = getApprovalWindow,
            getSshAgentApprovalCachePolicy = getApprovalCachePolicy,
            getSshAgentFilter = object : GetSshAgentFilter {
                override fun invoke(): Flow<SshAgentFilter> = flow {
                    filterReads++
                    emit(SshAgentFilter())
                }
            },
            scope = scope.backgroundScope,
            // The catalog the syncer writes for this vault, so locked requests prompt.
            sshAgentPublicKeyRepository = object : SshAgentPublicKeyRepository by SshAgentPublicKeyRepositoryEmpty {
                override fun getByPublicKey(publicKey: String): IO<List<SshAgentPublicKeyRow>> = {
                    listOf(
                        SshAgentPublicKeyRow(
                            accountId = "account", cipherId = "signer", canSign = true,
                            publicKeyBlobSha256 = "signer-hash", publicKey = key.publicKeyOpenSsh,
                            keyType = "ssh-ed25519", fingerprint = key.publicFingerprint, name = "Signer",
                        ),
                    )
                }
            },
            sessionId = "test",
            onApprovalRequest = {
                approvals++
                true
            },
        )

        private fun createSession() = MasterSession.Key(
            masterKey = MasterKey(MasterKdfVersion.V1, ByteArray(32)),
            session = sessionKoin.get<VaultSessionFactory>()
                .create(MasterKey(MasterKdfVersion.V1, ByteArray(32))),
            origin = MasterSession.Key.Authenticated,
            createdAt = Instant.parse("2024-01-01T00:00:00Z"),
        )
    }

    private class MutableVaultSession(initial: MasterSession) : GetVaultSession {
        private val state = MutableStateFlow(initial)
        override var valueOrNull: MasterSession
            get() = state.value
            set(value) { state.value = value }

        override fun invoke(): Flow<MasterSession> = state
    }

    private object NoOpLogRepository : LogRepository {
        override fun post(tag: String, message: String, level: LogLevel) = Unit

        override suspend fun add(tag: String, message: String, level: LogLevel) = Unit
    }
}

private fun unusedFilterService(): Nothing = error("This filter must not use an unrelated service")

private fun unusedCipherFilterContext() = CipherFilterContext(
    checkPasswordSetLeak = object : CheckPasswordSetLeak {
        override fun invoke(request: CheckPasswordSetLeakRequest): Nothing = unusedFilterService()
    },
    cipherSshKeyWeakCheck = object : CipherSshKeyWeakCheck {
        override fun invoke(cipher: DSecret): Nothing = unusedFilterService()
    },
    getAutofillDefaultMatchDetection = object : GetAutofillDefaultMatchDetection {
        override fun invoke(): Nothing = unusedFilterService()
    },
    equivalentDomainsBuilderFactory = EquivalentDomainsBuilderFactory(
        logRepository = LogRepositoryBridge(emptyList()),
        getEquivalentDomains = object : GetEquivalentDomains {
            override fun invoke(): Nothing = unusedFilterService()
        },
    ),
    cipherBreachCheck = object : CipherBreachCheck {
        override fun invoke(
            cipher: DSecret,
            breaches: HibpBreachGroup,
            matchType: DSecret.Uri.MatchType,
            equivalentDomains: EquivalentDomains,
        ): Nothing = unusedFilterService()
    },
    getBreaches = object : GetBreaches {
        override fun invoke(forceRefresh: Boolean): Nothing = unusedFilterService()
    },
    cipherIncompleteCheck = object : CipherIncompleteCheck {
        override fun invoke(cipher: DSecret): Nothing = unusedFilterService()
    },
    cipherExpiringCheck = object : CipherExpiringCheck {
        override fun invoke(cipher: DSecret, now: Instant): Nothing = unusedFilterService()
    },
    cipherUnsecureUrlCheck = object : CipherUnsecureUrlCheck {
        override fun invoke(url: String): Nothing = unusedFilterService()
    },
    tldService = object : TldService {
        override val version: String = "unused"
        override fun getDomainName(host: String): Nothing = unusedFilterService()
    },
    getTwoFa = object : GetTwoFa {
        override fun invoke(): Nothing = unusedFilterService()
    },
    getPasskeys = object : GetPasskeys {
        override fun invoke(): Nothing = unusedFilterService()
    },
    cipherUrlDuplicateCheck = object : CipherUrlDuplicateCheck {
        override fun invoke(
            first: DSecret.Uri,
            second: DSecret.Uri,
            matchType: DSecret.Uri.MatchType,
            equivalentDomains: EquivalentDomains,
        ): Nothing = unusedFilterService()
    },
    cipherUrlBroadCheck = object : CipherUrlBroadCheck {
        override fun invoke(
            ciphers: List<DSecret>,
            matchType: DSecret.Uri.MatchType,
            equivalentDomains: EquivalentDomainsBuilder,
        ): Nothing = unusedFilterService()
    },
    getWatchtowerAlerts = object : GetWatchtowerAlerts {
        override fun invoke(): Nothing = unusedFilterService()
    },
    getCheckPinPasswords = object : GetCheckPinPasswords {
        override fun invoke(): Nothing = unusedFilterService()
    },
)
