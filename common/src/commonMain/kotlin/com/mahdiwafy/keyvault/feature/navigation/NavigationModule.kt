package com.mahdiwafy.keyvault.feature.navigation

import com.mahdiwafy.keyvault.feature.attachmentpreview.AttachmentPreviewRouteFactory
import com.mahdiwafy.keyvault.feature.attachmentpreview.AttachmentPreviewRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.auth.AccountViewRouteFactory
import com.mahdiwafy.keyvault.feature.auth.AccountViewRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRouteFactory
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginTwofaRouteFactory
import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginTwofaRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.changepassword.ChangePasswordRouteFactory
import com.mahdiwafy.keyvault.feature.changepassword.ChangePasswordRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.datasafety.DataSafetyRouteFactory
import com.mahdiwafy.keyvault.feature.datasafety.DataSafetyRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.settings.autofill.AutofillSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.autofill.AutofillSettingsRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.settings.display.UiSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.display.UiSettingsRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.settings.other.OtherSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.other.OtherSettingsRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.settings.permissions.PermissionsSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.permissions.PermissionsSettingsRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.settings.security.SecuritySettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.security.SecuritySettingsRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.vault.folders.FoldersRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.folders.FoldersRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.vault.organizations.OrganizationsRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.organizations.OrganizationsRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.license.LicenseRouteFactory
import com.mahdiwafy.keyvault.feature.license.LicenseRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.onboarding.OnboardingRouteFactory
import com.mahdiwafy.keyvault.feature.onboarding.OnboardingRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.passkeys.PasskeysCredentialViewRouteFactory
import com.mahdiwafy.keyvault.feature.passkeys.PasskeysCredentialViewRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.privilegedapp.PrivilegedAppListRouteFactory
import com.mahdiwafy.keyvault.feature.privilegedapp.PrivilegedAppListRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.send.SendRouteFactory
import com.mahdiwafy.keyvault.feature.send.SendRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.send.view.SendViewRouteFactory
import com.mahdiwafy.keyvault.feature.send.view.SendViewRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.team.AboutTeamRouteFactory
import com.mahdiwafy.keyvault.feature.team.AboutTeamRouteFactoryDefault
import org.koin.dsl.module

class NavigationModule {
    val module = module {
        factory<AccountViewRouteFactory> {
            AccountViewRouteFactoryDefault
        }
        factory<BitwardenLoginRouteFactory> {
            BitwardenLoginRouteFactoryDefault
        }
        factory<BitwardenLoginTwofaRouteFactory> {
            BitwardenLoginTwofaRouteFactoryDefault
        }
        factory<AttachmentPreviewRouteFactory> {
            AttachmentPreviewRouteFactoryDefault
        }
        factory<AboutTeamRouteFactory> {
            AboutTeamRouteFactoryDefault
        }
        factory<ChangePasswordRouteFactory> {
            ChangePasswordRouteFactoryDefault
        }
        factory<ConfirmationRouteFactory> {
            ConfirmationRouteFactoryDefault
        }
        factory<DataSafetyRouteFactory> {
            DataSafetyRouteFactoryDefault
        }
        factory<CollectionsRouteFactory> {
            CollectionsRouteFactoryDefault
        }
        factory<FoldersRouteFactory> {
            FoldersRouteFactoryDefault
        }
        factory<LicenseRouteFactory> {
            LicenseRouteFactoryDefault
        }
        factory<OnboardingRouteFactory> {
            OnboardingRouteFactoryDefault
        }
        factory<AutofillSettingsRouteFactory> {
            AutofillSettingsRouteFactoryDefault
        }
        factory<OtherSettingsRouteFactory> {
            OtherSettingsRouteFactoryDefault
        }
        factory<OrganizationsRouteFactory> {
            OrganizationsRouteFactoryDefault
        }
        factory<PermissionsSettingsRouteFactory> {
            PermissionsSettingsRouteFactoryDefault
        }
        factory<SecuritySettingsRouteFactory> {
            SecuritySettingsRouteFactoryDefault
        }
        factory<UiSettingsRouteFactory> {
            UiSettingsRouteFactoryDefault
        }
        factory<PasskeysCredentialViewRouteFactory> {
            PasskeysCredentialViewRouteFactoryDefault
        }
        factory<PrivilegedAppListRouteFactory> {
            PrivilegedAppListRouteFactoryDefault
        }
        factory<VaultViewRouteFactory> {
            VaultViewRouteFactoryDefault
        }
        factory<VaultRouteFactory> {
            VaultRouteFactoryDefault
        }
        factory<SendRouteFactory> {
            SendRouteFactoryDefault
        }
        factory<SendViewRouteFactory> {
            SendViewRouteFactoryDefault
        }
    }
}
