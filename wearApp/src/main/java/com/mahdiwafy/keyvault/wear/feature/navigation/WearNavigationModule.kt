package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.feature.attachmentpreview.AttachmentPreviewRouteFactory
import com.mahdiwafy.keyvault.feature.auth.AccountViewRouteFactory
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRouteFactory
import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginTwofaRouteFactory
import com.mahdiwafy.keyvault.feature.changepassword.ChangePasswordRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.datasafety.DataSafetyRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.autofill.AutofillSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.display.UiSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.other.OtherSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.permissions.PermissionsSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.permissions.PermissionsSettingsRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.settings.security.SecuritySettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.folders.FoldersRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.organizations.OrganizationsRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRouteFactory
import com.mahdiwafy.keyvault.feature.license.LicenseRouteFactory
import com.mahdiwafy.keyvault.feature.onboarding.OnboardingRouteFactory
import com.mahdiwafy.keyvault.feature.passkeys.PasskeysCredentialViewRouteFactory
import com.mahdiwafy.keyvault.feature.privilegedapp.PrivilegedAppListRouteFactory
import com.mahdiwafy.keyvault.feature.send.SendRouteFactory
import com.mahdiwafy.keyvault.feature.send.view.SendViewRouteFactory
import com.mahdiwafy.keyvault.feature.team.AboutTeamRouteFactory
import org.koin.dsl.module

class WearNavigationModule {
    val module = module {
        factory<AccountViewRouteFactory> {
            AccountViewRouteFactoryWear
        }
        factory<BitwardenLoginRouteFactory> {
            BitwardenLoginRouteFactoryWear
        }
        factory<BitwardenLoginTwofaRouteFactory> {
            BitwardenLoginTwofaRouteFactoryWear
        }
        factory<AttachmentPreviewRouteFactory> {
            AttachmentPreviewRouteFactoryWear
        }
        factory<AboutTeamRouteFactory> {
            AboutTeamRouteFactoryWear
        }
        factory<ChangePasswordRouteFactory> {
            ChangePasswordRouteFactoryWear
        }
        factory<ConfirmationRouteFactory> {
            ConfirmationRouteFactoryWear
        }
        factory<DataSafetyRouteFactory> {
            DataSafetyRouteFactoryWear
        }
        factory<AutofillSettingsRouteFactory> {
            AutofillSettingsRouteFactoryWear
        }
        factory<OtherSettingsRouteFactory> {
            OtherSettingsRouteFactoryWear
        }
        factory<CollectionsRouteFactory> {
            CollectionsRouteFactoryWear
        }
        factory<FoldersRouteFactory> {
            FoldersRouteFactoryWear
        }
        factory<LicenseRouteFactory> {
            LicenseRouteFactoryWear
        }
        factory<OnboardingRouteFactory> {
            OnboardingRouteFactoryWear
        }
        factory<SecuritySettingsRouteFactory> {
            SecuritySettingsRouteFactoryWear
        }
        factory<UiSettingsRouteFactory> {
            UiSettingsRouteFactoryWear
        }
        factory<PasskeysCredentialViewRouteFactory> {
            PasskeysCredentialViewRouteFactoryWear
        }
        factory<PrivilegedAppListRouteFactory> {
            PrivilegedAppListRouteFactoryWear
        }
        factory<OrganizationsRouteFactory> {
            OrganizationsRouteFactoryWear
        }
        factory<VaultViewRouteFactory> {
            VaultViewRouteFactoryWear
        }
        factory<VaultRouteFactory> {
            VaultRouteFactoryWear
        }
        factory<SendViewRouteFactory> {
            SendViewRouteFactoryWear
        }
        factory<SendRouteFactory> {
            SendListRouteFactoryWear
        }

        factory<PermissionsSettingsRouteFactory> {
            PermissionsSettingsRouteFactoryDefault
        }
    }
}
