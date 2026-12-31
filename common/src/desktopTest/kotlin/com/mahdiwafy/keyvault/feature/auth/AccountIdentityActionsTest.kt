package com.mahdiwafy.keyvault.feature.auth

import com.mahdiwafy.keyvault.feature.auth.keyvault.keyvaultTestProxy
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeFakeScreen
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.click
import com.mahdiwafy.keyvault.feature.colorpicker.ColorPickerRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.navigation.RouteResultReceiver
import com.mahdiwafy.keyvault.keyvault.test.createProfile
import com.mahdiwafy.keyvault.ui.FlatItemAction
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AccountIdentityActionsTest {
    @Test
    fun editorsRemainAvailableWhenTheAccountHasNoName() = runBlocking {
        val screen = NativeFakeScreen()
        try {
            val scope = screen.create()
            val profile = createProfile("id", name = "")
            val actions = accountEditActions(
                scope = scope,
                profile = profile,
                confirmationRouteFactory = ConfirmationRouteFactoryDefault,
                putAccountNameById = keyvaultTestProxy { _, _ -> error("Name change was cancelled") },
                putAccountColorById = keyvaultTestProxy { _, _ -> error("No color was picked") },
            )
            assertEquals(listOf("account.name.edit", "account.name.editColor"), actions.map { it.id })
            var field: ConfirmationRoute.Args.Item.StringItem? = null
            screen.answers.add { args ->
                field = assertIs<ConfirmationRoute.Args.Item.StringItem>(args.items.single())
                ConfirmationResult.Deny
            }
            screen.click(actions.first().onClick!!)
            assertEquals("", field?.value)
            assertEquals(true, field?.canBeEmpty)
            screen.click(actions.last().onClick!!)
            val route = assertIs<RouteResultReceiver<*>>(screen.routes.single())
            val color = assertIs<ColorPickerRoute>(route.innerRoute)
            assertEquals(profile.accentColor.dark, color.args.color)
            assertTrue(screen.errors.isEmpty())
        } finally {
            screen.scope.cancel()
        }
    }

    @Test
    fun theNameMenuCopiesTheFullNameAndContainsNoEditors() = runBlocking {
        val screen = NativeFakeScreen()
        try {
            val scope = screen.create()
            val name = accountNameItem(scope, "Personal account", scope.copier())
            val actions = name.dropdown.filterIsInstance<FlatItemAction>()
            assertTrue(actions.none { it.id == "account.name.edit" || it.id == "account.name.editColor" })
            actions.single { it.id == "account.name.copy" }.onClick!!.invoke()
            assertEquals(listOf(name.value), screen.copied.toList())
        } finally {
            screen.scope.cancel()
        }
    }
}
