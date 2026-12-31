package com.mahdiwafy.keyvault.feature.home.settings.accounts.model

import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRoute
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.auth.keepass.KeePassLoginRoute
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeAccountAddRoute
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.RouteResultReceiver
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.labelRes
import kotlin.test.Test
import kotlin.test.assertEquals

class AddAccountOptionsTest {
    private val phone = Platform.Mobile.Android(
        isChromebook = false,
        isWatch = false,
        sdk = 34,
    )

    private val watch = phone.copy(isWatch = true)

    @Test
    fun `every platform lists only Bitwarden`() {
        listOf(phone, Platform.Desktop.Windows).forEach { platform ->
            assertEquals(
                listOf(AddAccountOption.BITWARDEN),
                addableAccountOptions(platform),
            )
        }
    }

    @Test
    fun `a watch lists only Bitwarden`() {
        assertEquals(
            listOf(AddAccountOption.BITWARDEN),
            addableAccountOptions(watch),
        )
    }

    @Test
    fun `the offered options form a single group`() {
        assertEquals(
            listOf(
                listOf(AddAccountOption.BITWARDEN),
            ),
            addableAccountOptions(phone).groups(),
        )
        assertEquals(
            listOf(listOf(AddAccountOption.BITWARDEN)),
            addableAccountOptions(watch).groups(),
        )
    }

    @Test
    fun `each option routes to the screen that adds its account`() {
        val factory = BitwardenLoginRouteFactoryDefault
        fun providerRoute(option: AddAccountOption) = (option.route(factory) {} as RouteResultReceiver<*>).innerRoute

        assertEquals(
            NativeAccountAddRoute(NativeAccountToken.Type.Private),
            AddAccountOption.PRIVATE_VAULT.route(factory) {},
        )
        assertEquals(
            NativeAccountAddRoute(NativeAccountToken.Type.Shareable),
            AddAccountOption.SHARED_VAULT.route(factory) {},
        )
        assertEquals(BitwardenLoginRoute(), providerRoute(AddAccountOption.BITWARDEN))
        assertEquals(KeePassLoginRoute, providerRoute(AddAccountOption.KEEPASS))
    }

    @Test
    fun `a vault is a native account titled as its account shows its type`() {
        listOf(
            AddAccountOption.PRIVATE_VAULT to NativeAccountToken.Type.Private,
            AddAccountOption.SHARED_VAULT to NativeAccountToken.Type.Shareable,
        ).forEach { (option, type) ->
            assertEquals(AccountType.NATIVE, option.accountType)
            assertEquals(type, option.nativeType)
            assertEquals(TextHolder.Res(type.labelRes), option.title)
            assertEquals(true, option.beta)
        }
        assertEquals(TextHolder.Value("Bitwarden"), AddAccountOption.BITWARDEN.title)
        assertEquals(TextHolder.Value("KeePass"), AddAccountOption.KEEPASS.title)
    }
}
