package com.mahdiwafy.keyvault.feature.home.settings.accounts.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRouteFactory
import com.mahdiwafy.keyvault.feature.auth.keepass.KeePassLoginRoute
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeAccountAddRoute
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.labelRes
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.addaccount_description_short_bitwarden_text
import com.mahdiwafy.keyvault.res.addaccount_description_short_keepass_text
import com.mahdiwafy.keyvault.res.addaccount_description_short_private_vault_text
import com.mahdiwafy.keyvault.res.addaccount_description_short_shared_vault_text
import org.jetbrains.compose.resources.StringResource

/**
 * One entry of an "add account" list, in the order the lists show them.
 * A native account is offered as two entries, one for each of its types.
 */
enum class AddAccountOption(
    val accountType: AccountType,
    /** The type of the native account it adds, or `null` for another provider. */
    val nativeType: NativeAccountToken.Type? = null,
    /** The name of the native account's type, as its account shows it, or the provider's name. */
    val title: TextHolder = nativeType?.labelRes?.wrap()
        ?: TextHolder.Value(accountType.fullName),
    val descriptionRes: StringResource,
    val icon: ImageVector = accountType.iconImageVector,
    val beta: Boolean = accountType.beta,
) {
    PRIVATE_VAULT(
        accountType = AccountType.NATIVE,
        nativeType = NativeAccountToken.Type.Private,
        descriptionRes = Res.string.addaccount_description_short_private_vault_text,
        icon = Icons.Outlined.Person,
    ),
    SHARED_VAULT(
        accountType = AccountType.NATIVE,
        nativeType = NativeAccountToken.Type.Shareable,
        descriptionRes = Res.string.addaccount_description_short_shared_vault_text,
        icon = Icons.Outlined.Group,
    ),
    BITWARDEN(
        accountType = AccountType.BITWARDEN,
        descriptionRes = Res.string.addaccount_description_short_bitwarden_text,
    ),
    KEEPASS(
        accountType = AccountType.KEEPASS,
        descriptionRes = Res.string.addaccount_description_short_keepass_text,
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

/**
 * The options in the groups a list shows apart: the vaults of KeyVault's own,
 * then the other providers. A group with no option is left out.
 */
fun List<AddAccountOption>.groups(): List<List<AddAccountOption>> = partition { it.nativeType != null }
    .toList()
    .filter { it.isNotEmpty() }

/** The screen that adds an account of this option. */
fun AddAccountOption.route(
    bitwardenLoginRouteFactory: BitwardenLoginRouteFactory,
    onProviderLogin: (Unit) -> Unit,
): Route = when (this) {
    AddAccountOption.PRIVATE_VAULT -> NativeAccountAddRoute(NativeAccountToken.Type.Private)
    AddAccountOption.SHARED_VAULT -> NativeAccountAddRoute(NativeAccountToken.Type.Shareable)
    AddAccountOption.BITWARDEN -> registerRouteResultReceiver(bitwardenLoginRouteFactory.create(), onProviderLogin)
    AddAccountOption.KEEPASS -> registerRouteResultReceiver(KeePassLoginRoute, onProviderLogin)
}
