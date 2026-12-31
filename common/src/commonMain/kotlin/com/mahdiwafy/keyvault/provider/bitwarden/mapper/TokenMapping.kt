package com.mahdiwafy.keyvault.provider.bitwarden.mapper

import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.core.store.bitwarden.FileLocation
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassToken
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.buildHost
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.buildWebVaultUrl
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.account_private_vault
import com.mahdiwafy.keyvault.res.account_shared_vault
import org.jetbrains.compose.resources.StringResource

/**
 * @param nativeHost the host a native account of the given type shows,
 * see [labelRes].
 */
fun ServiceToken.toDomain(
    nativeHost: (NativeAccountToken.Type) -> String,
): DAccount = when (this) {
    is BitwardenToken -> toDomain()
    is KeePassToken -> toDomain()
    is NativeAccountToken -> toDomain(host = nativeHost(type))
}

fun BitwardenToken.toDomain(): DAccount {
    val environment = env.back()
    return DAccount(
        id = AccountId(id),
        username = user.email,
        host = environment.buildHost(),
        webVaultUrl = environment.buildWebVaultUrl(),
        localVaultUrl = null,
        type = AccountType.BITWARDEN,
    )
}

fun KeePassToken.toDomain(): DAccount {
    val host = getHostName()
    return DAccount(
        id = AccountId(id),
        username = null,
        host = host,
        webVaultUrl = null,
        localVaultUrl = (database.location as? FileLocation.Local)?.uri,
        type = AccountType.KEEPASS,
    )
}

/**
 * @param host what the account shows in place of a server: the
 * name of its type, see [labelRes].
 */
fun NativeAccountToken.toDomain(
    host: String,
): DAccount = DAccount(
    id = AccountId(id),
    username = null,
    host = host,
    webVaultUrl = null,
    localVaultUrl = null,
    type = AccountType.NATIVE,
)

/**
 * The name of a native account's type. A native account shows it in
 * place of a host, and the "add account" lists offer each type by it.
 */
val NativeAccountToken.Type.labelRes: StringResource
    get() = when (this) {
        NativeAccountToken.Type.Private -> Res.string.account_private_vault
        NativeAccountToken.Type.Shareable -> Res.string.account_shared_vault
    }

fun KeePassToken.getHostName(): String = kotlin.run {
    // Focus on the dedicated file name
    // property if it is available.
    if (database.fileName.isNotEmpty()) {
        return@run database.fileName
    }

    database.location.displayName
}
