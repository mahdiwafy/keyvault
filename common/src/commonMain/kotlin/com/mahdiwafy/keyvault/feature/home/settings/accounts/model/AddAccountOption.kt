package com.mahdiwafy.keyvault.feature.home.settings.accounts.model

import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRouteFactory
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.addaccount_description_short_bitwarden_text
import org.jetbrains.compose.resources.StringResource

/**
 * One entry of an "add account" list. KeyVault is a Bitwarden/Vaultwarden
 * client, so the only entry is a Bitwarden account.
 */
enum class AddAccountOption(
    val accountType: AccountType,
    val title: TextHolder = TextHolder.Value(accountType.fullName),
    val descriptionRes: StringResource,
    val icon: ImageVector = accountType.iconImageVector,
    val beta: Boolean = accountType.beta,
) {
    BITWARDEN(
        accountType = AccountType.BITWARDEN,
        descriptionRes = Res.string.addaccount_description_short_bitwarden_text,
    ),
}

/**
 * The entries every "add account" list offers: those of the
 * [addableAccountTypes], in the order of [AddAccountOption].
 */
fun addableAccountOptions(platform: Platform = CurrentPlatform): List<AddAccountOption> {
    val types = addableAccountTypes(platform)
    return AddAccountOption.entries
        .filter { option -> option.accountType in types }
}

/** The options in the groups a list shows apart; a single group today. */
fun List<AddAccountOption>.groups(): List<List<AddAccountOption>> =
    listOf(this).filter { it.isNotEmpty() }

/** The screen that adds an account of this option. */
fun AddAccountOption.route(
    bitwardenLoginRouteFactory: BitwardenLoginRouteFactory,
    onProviderLogin: (Unit) -> Unit,
): Route = when (this) {
    AddAccountOption.BITWARDEN -> registerRouteResultReceiver(bitwardenLoginRouteFactory.create(), onProviderLogin)
}
