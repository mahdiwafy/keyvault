package com.mahdiwafy.keyvault.feature.auth.nativeaccount

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.awaitConfirmation
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeSigningAction
import com.mahdiwafy.keyvault.provider.nativeaccount.pairing.NATIVE_PERSON_NAME_LIMIT
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativePerson
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.continue_
import com.mahdiwafy.keyvault.res.error_native_host_no_such_person
import com.mahdiwafy.keyvault.res.error_native_person_name_too_long
import com.mahdiwafy.keyvault.res.generic_name
import com.mahdiwafy.keyvault.res.native_person_name_changed
import com.mahdiwafy.keyvault.res.native_person_rename
import com.mahdiwafy.keyvault.res.native_person_rename_confirm
import com.mahdiwafy.keyvault.res.native_person_rename_self
import com.mahdiwafy.keyvault.res.native_person_rename_self_text
import com.mahdiwafy.keyvault.res.native_person_rename_text
import com.mahdiwafy.keyvault.res.rename
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.coroutines.flow.first

private const val NAME_KEY = "name"

/** Both ways to name a person use the same protocol limit, measured after trimming. */
internal suspend fun RememberStateFlowScope.askNativePersonName(
    factory: ConfirmationRouteFactory,
    vector: ImageVector,
    title: String,
    value: String = "",
    message: String? = null,
): String? {
    val item = ConfirmationRoute.Args.Item.StringItem(
        key = NAME_KEY,
        title = translate(Res.string.generic_name),
        value = value,
        canBeEmpty = false,
        ephemeral = true,
    )
    val args = ConfirmationRoute.Args(
        icon = icon(vector),
        title = title,
        message = message,
        items = listOf(item),
        confirmLabel = translate(Res.string.continue_),
        validate = { fields ->
            val name = (fields[NAME_KEY] as? String).orEmpty().trim()
            if (name.encodeToByteArray().size > NATIVE_PERSON_NAME_LIMIT) {
                mapOf(NAME_KEY to Res.string.error_native_person_name_too_long.wrap())
            } else {
                emptyMap()
            }
        },
    )
    val result = awaitConfirmation(factory, args) as? ConfirmationResult.Confirm
    return (result?.data?.get(NAME_KEY) as? String)?.trim()?.takeIf { it.isNotEmpty() }
}

internal fun RememberStateFlowScope.nativeRenameItem(
    changes: NativeAccountChanges,
    person: NativePerson,
) = FlatItemAction(
    id = "rename",
    icon = Icons.Outlined.Edit,
    title = if (person.isOwn) Res.string.native_person_rename_self.wrap() else Res.string.rename.wrap(),
    onClick = onClick { changes.run { renameNativePerson(changes, person) } },
)

/** The draft belongs to the person ID. Never use a disambiguated display label as the name. */
private suspend fun RememberStateFlowScope.renameNativePerson(
    changes: NativeAccountChanges,
    person: NativePerson,
) {
    val actions = changes.actions
    val title = translate(if (person.isOwn) Res.string.native_person_rename_self else Res.string.native_person_rename)
    val audience = translate(
        if (person.isOwn) Res.string.native_person_rename_self_text else Res.string.native_person_rename_text,
    )
    var draft = person.name.orEmpty()
    while (true) {
        val people = actions.peopleNow.first().people
        ensureScreenOpen()
        val current = people.firstOrNull { it.id == person.id && it.active }
        val previous = current?.nameId ?: return showNativeError(Res.string.error_native_host_no_such_person)
        val shown = nativePersonDialogName(people, person.id)
        val changed = if (previous != person.nameId) {
            translate(Res.string.native_person_name_changed, shown)
        } else {
            null
        }
        draft = askNativePersonName(
            factory = actions.confirmationRouteFactory,
            vector = Icons.Outlined.Edit,
            title = title,
            value = draft,
            message = listOfNotNull(changed, audience).joinToString("\n\n"),
        )?.takeUnless { it == current.name?.trim() } ?: break
        val change = NativeSigningAction.Rename(person.id, previous, draft)
        val result = runNativeChange(
            accountId = actions.accountId,
            manager = actions.host.approvals,
            factory = actions.confirmationRouteFactory,
            title = title,
            action = change,
            icon = icon(Icons.Outlined.Edit),
            subtitle = translate(Res.string.native_person_rename_confirm, shown, draft),
        ) { actions.host.rename(actions.accountId, change, it) }
        if (result != null && result.getOrNull() != NativeHostAnswer.PlanChanged) return showAnswer(result)
    }
}
