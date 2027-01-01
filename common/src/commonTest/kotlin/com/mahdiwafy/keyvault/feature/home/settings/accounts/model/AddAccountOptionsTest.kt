package com.mahdiwafy.keyvault.feature.home.settings.accounts.model

import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRoute
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.RouteResultReceiver
import com.mahdiwafy.keyvault.platform.Platform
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
        listOf(phone, watch, Platform.Desktop.Windows).forEach { platform ->
            assertEquals(
                listOf(AddAccountOption.BITWARDEN),
                addableAccountOptions(platform),
            )
        }
    }

    @Test
    fun `the offered options form a single group`() {
        assertEquals(
            listOf(listOf(AddAccountOption.BITWARDEN)),
            addableAccountOptions(phone).groups(),
        )
    }

    @Test
    fun `the Bitwarden option routes to the Bitwarden login`() {
        val route = AddAccountOption.BITWARDEN.route(BitwardenLoginRouteFactoryDefault) {}
        assertEquals(BitwardenLoginRoute(), (route as RouteResultReceiver<*>).innerRoute)
        assertEquals(TextHolder.Value("Bitwarden"), AddAccountOption.BITWARDEN.title)
        assertEquals(AccountType.BITWARDEN, AddAccountOption.BITWARDEN.accountType)
    }
}
