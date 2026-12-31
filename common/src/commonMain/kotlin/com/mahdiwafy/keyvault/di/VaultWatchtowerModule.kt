package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.model.CipherFilterContext
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.GpgKeyserverStateEvaluator
import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.BreachesLocalDataSource
import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.BreachesRemoteDataSource
import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.BreachesRepository
import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.impl.BreachesLocalDataSourceImpl
import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.impl.BreachesRemoteDataSourceImpl
import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.impl.BreachesRepositoryImpl
import com.mahdiwafy.keyvault.common.service.hibp.passwords.PasswordPwnageDataSourceLocal
import com.mahdiwafy.keyvault.common.service.hibp.passwords.PasswordPwnageDataSourceRemote
import com.mahdiwafy.keyvault.common.service.hibp.passwords.PasswordPwnageRepository
import com.mahdiwafy.keyvault.common.service.hibp.passwords.impl.PasswordPwnageDataSourceLocalImpl
import com.mahdiwafy.keyvault.common.service.hibp.passwords.impl.PasswordPwnageDataSourceRemoteImpl
import com.mahdiwafy.keyvault.common.service.hibp.passwords.impl.PasswordPwnageRepositoryImpl
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.usecase.CheckPasswordLeak
import com.mahdiwafy.keyvault.common.usecase.CheckPasswordSetLeak
import com.mahdiwafy.keyvault.common.usecase.CheckUsernameLeak
import com.mahdiwafy.keyvault.common.usecase.CipherBreachCheck
import com.mahdiwafy.keyvault.common.usecase.GetBreaches
import com.mahdiwafy.keyvault.common.usecase.GetBreachesLatestDate
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerAlerts
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerUnreadAlerts
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerUnreadCount
import com.mahdiwafy.keyvault.common.usecase.MarkAllWatchtowerAlertAsNotRead
import com.mahdiwafy.keyvault.common.usecase.MarkAllWatchtowerAlertAsRead
import com.mahdiwafy.keyvault.common.usecase.MarkWatchtowerAlertAsRead
import com.mahdiwafy.keyvault.common.usecase.MarkWatchtowerAlertsAsRead
import com.mahdiwafy.keyvault.common.usecase.PatchWatchtowerAlertCipher
import com.mahdiwafy.keyvault.common.usecase.ResetAllWatchtowerAlert
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.impl.GetBreachesImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBreachesLatestDateImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GpgWatchtowerPolicy
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerBroadUris
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerDuplicateUris
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerExpiring
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerGpgKeyPublishing
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerGpgKeyUnusable
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerInactivePasskey
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerInactiveTfa
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerIncomplete
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerPasswordPwned
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerPasswordStrength
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerResetState
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerSshCertificateUnusable
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerSshKeyStrength
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerTwoFaUnusable
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerUnsecureWebsite
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerWeakGpgKey
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerWebsitePwned
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CheckPasswordLeakImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CheckPasswordSetLeakImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CheckUsernameLeakImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherBreachCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetWatchtowerAlertsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetWatchtowerUnreadAlertsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetWatchtowerUnreadCountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.MarkAllWatchtowerAlertAsNotReadImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.MarkAllWatchtowerAlertAsReadImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.MarkWatchtowerAlertAsReadImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.MarkWatchtowerAlertsAsReadImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PatchWatchtowerAlertCipherImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ResetAllWatchtowerAlertImpl
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.scoped

internal class VaultWatchtowerModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<CipherFilterContext>()

            scoped<GetWatchtowerAlertsImpl>() bind GetWatchtowerAlerts::class

            scoped<GetWatchtowerUnreadAlertsImpl>() bind GetWatchtowerUnreadAlerts::class

            scoped<GetWatchtowerUnreadCountImpl>() bind GetWatchtowerUnreadCount::class

            scoped<MarkAllWatchtowerAlertAsNotReadImpl>() bind MarkAllWatchtowerAlertAsNotRead::class

            scoped<MarkAllWatchtowerAlertAsReadImpl>() bind MarkAllWatchtowerAlertAsRead::class

            scoped<MarkWatchtowerAlertAsReadImpl>() bind MarkWatchtowerAlertAsRead::class

            scoped<MarkWatchtowerAlertsAsReadImpl>() bind MarkWatchtowerAlertsAsRead::class

            scoped<WatchtowerInactivePasskey>()

            scoped<WatchtowerInactiveTfa>()

            scoped<WatchtowerDuplicateUris>()

            scoped<WatchtowerBroadUris>()

            scoped<WatchtowerPasswordStrength>()

            scoped<WatchtowerSshKeyStrength>()

            scoped<WatchtowerSshCertificateUnusable>()

            scoped<WatchtowerTwoFaUnusable>()

            scoped<GpgWatchtowerPolicy>()

            scoped<WatchtowerGpgKeyUnusable>()

            scoped<WatchtowerWeakGpgKey>()

            scoped<WatchtowerGpgKeyPublishing> {
                WatchtowerGpgKeyPublishing(
                    keyserverStateRepository = get(),
                    getCiphers = get(),
                    evaluator = GpgKeyserverStateEvaluator(reconciler = get(), resolver = get()),
                    scope = get<WindowCoroutineScope>(),
                )
            }

            scoped<WatchtowerPasswordPwned>()

            scoped<WatchtowerWebsitePwned>()

            scoped<WatchtowerIncomplete>()

            scoped<WatchtowerExpiring>()

            scoped<WatchtowerUnsecureWebsite>()

            scoped<CipherBreachCheckImpl>() bind CipherBreachCheck::class

            scoped<CheckPasswordLeakImpl>() bind CheckPasswordLeak::class

            scoped<CheckPasswordSetLeakImpl>() bind CheckPasswordSetLeak::class

            scoped<CheckUsernameLeakImpl>() bind CheckUsernameLeak::class

            scoped<PasswordPwnageDataSourceLocal> {
                PasswordPwnageDataSourceLocalImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<PasswordPwnageDataSourceRemoteImpl>() bind PasswordPwnageDataSourceRemote::class

            scoped<PasswordPwnageRepositoryImpl>() bind PasswordPwnageRepository::class

            scoped<BreachesRemoteDataSourceImpl>() bind BreachesRemoteDataSource::class

            scoped<BreachesLocalDataSource> {
                BreachesLocalDataSourceImpl(
                    store = get<KeyValueStoreFactory>().get(Files.BREACHES),
                    json = get(),
                    passwordPwnageDataSourceLocal = get(),
                )
            }

            scoped<BreachesRepositoryImpl>() bind BreachesRepository::class

            scoped<GetBreachesImpl>() bind GetBreaches::class

            scoped<GetBreachesLatestDateImpl>() bind GetBreachesLatestDate::class

            scoped<PatchWatchtowerAlertCipherImpl>() bind PatchWatchtowerAlertCipher::class

            scoped<WatchtowerResetState>()
            scoped<ResetAllWatchtowerAlertImpl>() bind ResetAllWatchtowerAlert::class
        }
    }
}
