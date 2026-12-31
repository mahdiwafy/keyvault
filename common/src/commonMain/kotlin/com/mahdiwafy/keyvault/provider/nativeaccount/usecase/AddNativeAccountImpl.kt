package com.mahdiwafy.keyvault.provider.nativeaccount.usecase

import com.mahdiwafy.keyvault.common.exception.PasswordMismatchException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.AddNativeAccount
import com.mahdiwafy.keyvault.common.usecase.AddNativeAccountParams
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByPasswordUseCase
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkThisDevice
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.common.usecase.MarkBackupAsDirty
import com.mahdiwafy.keyvault.common.usecase.premium
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.core.store.bitwarden.normalized
import com.mahdiwafy.keyvault.feature.nativeaccount.model.AccountType
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddAccountUtils
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeAccountCleanup
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeAccountFactory
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeDeviceLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlin.time.Clock

/**
 * Makes a new native account on this device, private or shareable as the params say.
 *
 * 1. the app password is checked first: a seed wrapped under a mistyped password is lost;
 * 2. outside the lock, the secrets are drawn, the signing seed and the kit's code wrapped, and
 *    the protocol module's writer makes the account's objects;
 * 3. under the lock, in one transaction, the `account` row, the protocol's state, and every
 *    row the app reads, by a rebuild.
 *
 * The account uses the relay chosen at creation. Its `deviceAdd` carries the name linked
 * devices know this device by, and its platform.
 *
 * Adding a second account needs premium, as for the other kinds.
 */
class AddNativeAccountImpl(
    private val getPurchased: GetPurchased,
    private val getAccounts: GetAccounts,
    private val confirmAccessByPassword: ConfirmAccessByPasswordUseCase,
    private val db: VaultDatabaseManager,
    private val factory: NativeAccountFactory,
    private val cleanup: NativeAccountCleanup,
    private val markBackupAsDirty: MarkBackupAsDirty,
    private val clock: Clock,
    /** The name of this device, also before its first link. */
    private val getAppLinkThisDevice: GetAppLinkThisDevice,
) : AddNativeAccount {
    companion object {
        private const val TAG = "AddAccount.native"
    }

    override fun invoke(params: AddNativeAccountParams): IO<AccountId> = ioEffect(Dispatchers.Default) {
        val confirmed = confirmAccessByPassword(params.password).bind()
        if (!confirmed) throw PasswordMismatchException()
        // Finish what the removal of an account left, before an
        // account can be added again.
        cleanup.finish().bind()

        val network = params.network.normalized()
        val type = when (params.type) {
            NativeAccountToken.Type.Private -> AccountType.Private
            NativeAccountToken.Type.Shareable -> AccountType.Shareable
        }
        val device = NativeDeviceLabel(getAppLinkThisDevice().first().label)
        factory.draft(params.name, type, device.label, device.platform).use { draft ->
            val token = factory.token(draft, params.password).copy(
                relayUrl = network.relayUrl,
                iceUrl = network.iceUrl,
                relayAccessToken = network.accessToken,
                relayStorage = network.relayStorage,
            )
            db.mutate(TAG) { database ->
                check(cleanup.isFinished(database, token.account)) {
                    "The removal of this account is not finished."
                }
                database.transaction {
                    factory.install(database, token, draft, clock.now())
                }
            }.bind()
            AccountId(token.id)
        }
    }
        // Require premium for adding more than
        // one account.
        .premium(
            getPurchased = getPurchased,
            predicate = AddAccountUtils.getPremiumAddAccountPredicateIo(
                getAccounts = getAccounts,
            ),
        )
        .effectTap {
            markBackupAsDirty()
                .bind()
        }
}
