package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.android.downloader.journal.BarcodeUsageHistoryRepository
import com.mahdiwafy.keyvault.android.downloader.journal.BarcodeUsageHistoryRepositoryImpl
import com.mahdiwafy.keyvault.android.downloader.journal.CipherHistoryOpenedRepository
import com.mahdiwafy.keyvault.android.downloader.journal.CipherHistoryOpenedRepositoryImpl
import com.mahdiwafy.keyvault.android.downloader.journal.CliAgentUsageHistoryRepository
import com.mahdiwafy.keyvault.android.downloader.journal.CliAgentUsageHistoryRepositoryImpl
import com.mahdiwafy.keyvault.android.downloader.journal.GeneratorHistoryRepository
import com.mahdiwafy.keyvault.android.downloader.journal.GeneratorHistoryRepositoryImpl
import com.mahdiwafy.keyvault.android.downloader.journal.GpgUsageHistoryRepository
import com.mahdiwafy.keyvault.android.downloader.journal.GpgUsageHistoryRepositoryImpl
import com.mahdiwafy.keyvault.android.downloader.journal.SshUsageHistoryRepository
import com.mahdiwafy.keyvault.android.downloader.journal.SshUsageHistoryRepositoryImpl
import com.mahdiwafy.keyvault.common.service.pendinghistory.PendingUsageHistoryFlushRunner
import com.mahdiwafy.keyvault.common.service.pendinghistory.PendingUsageHistoryFlushRunnerImpl
import com.mahdiwafy.keyvault.common.service.pendinghistory.PendingUsageHistoryFlusher
import com.mahdiwafy.keyvault.common.service.relays.repo.GeneratorEmailRelayRepository
import com.mahdiwafy.keyvault.common.service.relays.repo.GeneratorEmailRelayRepositoryImpl
import com.mahdiwafy.keyvault.common.service.wordlist.repo.GeneratorWordlistRepository
import com.mahdiwafy.keyvault.common.service.wordlist.repo.GeneratorWordlistWordRepository
import com.mahdiwafy.keyvault.common.service.wordlist.repo.impl.GeneratorWordlistRepositoryImpl
import com.mahdiwafy.keyvault.common.service.wordlist.repo.impl.GeneratorWordlistWordRepositoryImpl
import com.mahdiwafy.keyvault.common.usecase.AddCipherOpenedHistory
import com.mahdiwafy.keyvault.common.usecase.AddCipherUsedAutofillHistory
import com.mahdiwafy.keyvault.common.usecase.AddCipherUsedPasskeyHistory
import com.mahdiwafy.keyvault.common.usecase.AddCliAgentUsageHistory
import com.mahdiwafy.keyvault.common.usecase.AddEmailRelay
import com.mahdiwafy.keyvault.common.usecase.AddGeneratorHistory
import com.mahdiwafy.keyvault.common.usecase.AddGpgUsageHistory
import com.mahdiwafy.keyvault.common.usecase.AddSshUsageHistory
import com.mahdiwafy.keyvault.common.usecase.AddWordlist
import com.mahdiwafy.keyvault.common.usecase.CipherRemovePasswordHistory
import com.mahdiwafy.keyvault.common.usecase.CipherRemovePasswordHistoryById
import com.mahdiwafy.keyvault.common.usecase.EditWordlist
import com.mahdiwafy.keyvault.common.usecase.EditWordlistWords
import com.mahdiwafy.keyvault.common.usecase.GetBarcodeUsageHistory
import com.mahdiwafy.keyvault.common.usecase.GetCipherLastUsed
import com.mahdiwafy.keyvault.common.usecase.GetCipherOpenedHistory
import com.mahdiwafy.keyvault.common.usecase.GetCliAgentUsageHistory
import com.mahdiwafy.keyvault.common.usecase.GetCliAgentUsageHistoryCount
import com.mahdiwafy.keyvault.common.usecase.GetEmailRelays
import com.mahdiwafy.keyvault.common.usecase.GetGeneratorHistory
import com.mahdiwafy.keyvault.common.usecase.GetGpgUsageHistory
import com.mahdiwafy.keyvault.common.usecase.GetGpgUsageHistoryCount
import com.mahdiwafy.keyvault.common.usecase.GetSshUsageHistory
import com.mahdiwafy.keyvault.common.usecase.GetSshUsageHistoryCount
import com.mahdiwafy.keyvault.common.usecase.GetWordlistPrimitive
import com.mahdiwafy.keyvault.common.usecase.GetWordlists
import com.mahdiwafy.keyvault.common.usecase.PutBarcodeUsageHistory
import com.mahdiwafy.keyvault.common.usecase.RemoveAgentHistoryOlderThan
import com.mahdiwafy.keyvault.common.usecase.RemoveCipherUsageHistoryOlderThan
import com.mahdiwafy.keyvault.common.usecase.RemoveCliAgentUsageHistory
import com.mahdiwafy.keyvault.common.usecase.RemoveEmailRelayById
import com.mahdiwafy.keyvault.common.usecase.RemoveGeneratorHistory
import com.mahdiwafy.keyvault.common.usecase.RemoveGeneratorHistoryById
import com.mahdiwafy.keyvault.common.usecase.RemoveGeneratorHistoryOlderThan
import com.mahdiwafy.keyvault.common.usecase.RemoveGpgUsageHistory
import com.mahdiwafy.keyvault.common.usecase.RemoveSshUsageHistory
import com.mahdiwafy.keyvault.common.usecase.RemoveWordlistById
import com.mahdiwafy.keyvault.common.usecase.impl.AddEmailRelayImpl
import com.mahdiwafy.keyvault.common.usecase.impl.AddGeneratorHistoryImpl
import com.mahdiwafy.keyvault.common.usecase.impl.AddWordlistImpl
import com.mahdiwafy.keyvault.common.usecase.impl.EditWordlistImpl
import com.mahdiwafy.keyvault.common.usecase.impl.EditWordlistWordsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBarcodeUsageHistoryImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGeneratorHistoryImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutBarcodeUsageHistoryImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RemoveGeneratorHistoryByIdImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RemoveGeneratorHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddCipherOpenedHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddCipherUsedAutofillHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddCipherUsedPasskeyHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddCliAgentUsageHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddGpgUsageHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddSshUsageHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherRemovePasswordHistoryByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherRemovePasswordHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCipherLastUsedImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCipherOpenedHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCliAgentUsageHistoryCountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCliAgentUsageHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetEmailRelaysImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetGpgUsageHistoryCountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetGpgUsageHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetSshUsageHistoryCountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetSshUsageHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetWordlistPrimitiveImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetWordlistsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveAgentHistoryOlderThanImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveCliAgentUsageHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveEmailRelayByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveGpgUsageHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveSshUsageHistoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveWordlistByIdImpl
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.scoped

internal class VaultHistoryModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<GetEmailRelaysImpl> {
                GetEmailRelaysImpl(
                    generatorEmailRelayRepository = get(),
                )
            } bind GetEmailRelays::class

            scoped<AddEmailRelayImpl>() bind AddEmailRelay::class

            scoped<RemoveEmailRelayByIdImpl>() bind RemoveEmailRelayById::class

            scoped<GetWordlistPrimitiveImpl> {
                GetWordlistPrimitiveImpl(
                    generatorWordlistWordRepository = get(),
                )
            } bind GetWordlistPrimitive::class

            scoped<GetWordlistsImpl> {
                GetWordlistsImpl(
                    generatorWordlistRepository = get(),
                )
            } bind GetWordlists::class

            scoped<AddWordlistImpl>() bind AddWordlist::class

            scoped<EditWordlistImpl>() bind EditWordlist::class

            scoped<EditWordlistWordsImpl>() bind EditWordlistWords::class

            scoped<RemoveWordlistByIdImpl>() bind RemoveWordlistById::class

            scoped<PendingUsageHistoryFlusher>()

            scoped<PendingUsageHistoryFlushRunner> {
                PendingUsageHistoryFlushRunnerImpl(
                    flush = get<PendingUsageHistoryFlusher>()::flush,
                    logRepository = get(),
                )
            }

            scoped<GetGeneratorHistoryImpl>() bind GetGeneratorHistory::class

            scoped<RemoveGeneratorHistoryOlderThan> {
                val repository = get<GeneratorHistoryRepository>()
                RemoveGeneratorHistoryOlderThan(repository::removeOlderThan)
            }

            scoped<RemoveGeneratorHistoryImpl>() bind RemoveGeneratorHistory::class

            scoped<RemoveGeneratorHistoryByIdImpl>() bind RemoveGeneratorHistoryById::class

            scoped<AddGeneratorHistoryImpl>() bind AddGeneratorHistory::class

            scoped<GetBarcodeUsageHistoryImpl>() bind GetBarcodeUsageHistory::class

            scoped<PutBarcodeUsageHistoryImpl>() bind PutBarcodeUsageHistory::class

            scoped<AddCipherOpenedHistoryImpl>() bind AddCipherOpenedHistory::class

            scoped<AddCipherUsedAutofillHistoryImpl>() bind AddCipherUsedAutofillHistory::class

            scoped<AddCipherUsedPasskeyHistoryImpl>() bind AddCipherUsedPasskeyHistory::class

            scoped<AddSshUsageHistoryImpl>() bind AddSshUsageHistory::class

            scoped<GetSshUsageHistoryImpl>() bind GetSshUsageHistory::class

            scoped<GetSshUsageHistoryCountImpl>() bind GetSshUsageHistoryCount::class

            scoped<RemoveSshUsageHistoryImpl>() bind RemoveSshUsageHistory::class

            scoped<AddGpgUsageHistoryImpl>() bind AddGpgUsageHistory::class

            scoped<GetGpgUsageHistoryImpl>() bind GetGpgUsageHistory::class

            scoped<GetGpgUsageHistoryCountImpl>() bind GetGpgUsageHistoryCount::class

            scoped<RemoveGpgUsageHistoryImpl>() bind RemoveGpgUsageHistory::class

            scoped<AddCliAgentUsageHistoryImpl>() bind AddCliAgentUsageHistory::class

            scoped<GetCliAgentUsageHistoryImpl>() bind GetCliAgentUsageHistory::class

            scoped<GetCliAgentUsageHistoryCountImpl>() bind GetCliAgentUsageHistoryCount::class

            scoped<RemoveCliAgentUsageHistoryImpl>() bind RemoveCliAgentUsageHistory::class

            scoped<RemoveAgentHistoryOlderThanImpl>() bind RemoveAgentHistoryOlderThan::class

            scoped<GetCipherOpenedHistoryImpl>() bind GetCipherOpenedHistory::class

            scoped<RemoveCipherUsageHistoryOlderThan> {
                val repository = get<CipherHistoryOpenedRepository>()
                RemoveCipherUsageHistoryOlderThan(repository::removeOlderThan)
            }
            scoped<GetCipherLastUsedImpl>() bind GetCipherLastUsed::class

            scoped<CipherHistoryOpenedRepository> {
                CipherHistoryOpenedRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<BarcodeUsageHistoryRepository> {
                BarcodeUsageHistoryRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<SshUsageHistoryRepository> {
                SshUsageHistoryRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<GpgUsageHistoryRepository> {
                GpgUsageHistoryRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<CliAgentUsageHistoryRepository> {
                CliAgentUsageHistoryRepositoryImpl(
                    databaseManager = get(),
                    json = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<GeneratorHistoryRepository> {
                GeneratorHistoryRepositoryImpl(
                    databaseManager = get(),
                    base64Service = get(),
                    keyPairGenerator = get(),
                    json = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<GeneratorEmailRelayRepository> {
                GeneratorEmailRelayRepositoryImpl(
                    databaseManager = get(),
                    json = get(),
                    dispatcher = databaseDispatcher(),
                    recorder = get(),
                )
            }

            scoped<GeneratorWordlistRepository> {
                GeneratorWordlistRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                    recorder = get(),
                )
            }

            scoped<GeneratorWordlistWordRepository> {
                GeneratorWordlistWordRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<CipherRemovePasswordHistoryByIdImpl>() bind CipherRemovePasswordHistoryById::class

            scoped<CipherRemovePasswordHistoryImpl>() bind CipherRemovePasswordHistory::class
        }
    }
}
