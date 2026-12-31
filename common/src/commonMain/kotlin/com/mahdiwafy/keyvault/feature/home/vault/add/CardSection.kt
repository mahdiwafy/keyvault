package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.common.model.create.brand
import com.mahdiwafy.keyvault.common.model.create.card
import com.mahdiwafy.keyvault.common.model.create.cardholderName
import com.mahdiwafy.keyvault.common.model.create.code
import com.mahdiwafy.keyvault.common.model.create.expMonth
import com.mahdiwafy.keyvault.common.model.create.expYear
import com.mahdiwafy.keyvault.common.model.create.number
import com.mahdiwafy.keyvault.common.model.creditCards
import com.mahdiwafy.keyvault.common.util.flow.persistingStateIn
import com.mahdiwafy.keyvault.common.util.validLuhn
import com.mahdiwafy.keyvault.feature.auth.common.TextCell
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldHandle
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.datepicker.DatePickerResult
import com.mahdiwafy.keyvault.feature.datepicker.DatePickerRoute
import com.mahdiwafy.keyvault.feature.editor.FieldRule
import com.mahdiwafy.keyvault.feature.editor.editAt
import com.mahdiwafy.keyvault.feature.editor.model.EditorItem
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.presentation.editor.ValidationIssue
import com.mahdiwafy.keyvault.res.*
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine

private val number = VaultFieldSpec(
    "card.number",
    Res.string.card_number,
    CreateRequest.card.number,
    VaultFieldSpec.Kind.CardNumber,
    rules = listOf(
        FieldRule(Res.string.error_invalid_card_number, ValidationIssue.Severity.Warning) { !validCardNumber(it) },
    ),
) { it.card?.number }
private val brand = VaultFieldSpec(
    "card.brand",
    Res.string.card_type,
    CreateRequest.card.brand,
) { it.card?.brand }
private val code = VaultFieldSpec(
    "card.code",
    Res.string.card_cvv,
    CreateRequest.card.code,
    VaultFieldSpec.Kind.Digits,
) { it.card?.code }
private val expiryMonth = VaultFieldSpec(
    "card.exp.month",
    Res.string.card_expiry_month,
    CreateRequest.card.expMonth,
    controlId = "card.exp",
) { it.card?.expMonth }
private val expiryYear = VaultFieldSpec(
    "card.exp.year",
    Res.string.card_expiry_year,
    CreateRequest.card.expYear,
    controlId = "card.exp",
) { it.card?.expYear }
private val holder = VaultFieldSpec(
    "card.cardholderName",
    Res.string.cardholder_name,
    CreateRequest.card.cardholderName,
) { it.card?.cardholderName }

internal val cardFields = listOf(number, brand, code, expiryMonth, expiryYear, holder)

internal suspend fun RememberStateFlowScope.produceCardSection(
    form: VaultForm,
    args: AddRoute.Args,
): List<EditorItem> = buildList {
    val brands = creditCards.map { it.name }.toPersistentList()
    addAll(
        textItems(
            form,
            args,
            number,
            hint = "4111 1111 1111 1111",
        ),
    )
    addAll(textItems(form, args, brand, hint = brands.firstOrNull(), options = brands))
    addAll(textItems(form, args, code, hint = "111"))
    add(expiryItem(form))
    addAll(textItems(form, args, holder))
}

private fun validCardNumber(value: String): Boolean {
    val digits = value.filter { it in '0'..'9' }
    if (digits.isEmpty()) return true
    val luhn by lazy { validLuhn(digits) }
    return creditCards.any { type ->
        when {
            !type.eagerPattern.containsMatchIn(digits) -> false
            digits.length < type.digits.first -> true
            digits.length !in type.digits -> false
            else -> type.pattern.matches(digits) && (!type.luhn || luhn)
        }
    }
}

private fun TextFieldHandle.model(cell: TextCell) = TextFieldModel(
    id = id,
    text = cell.text,
    textRevision = cell.revision,
    onChange = editAt(cell.revision),
    onSetText = ::setText,
)

private suspend fun RememberStateFlowScope.expiryItem(form: VaultForm): EditorItem.DateMonthYear {
    val month = form.controls[expiryMonth.input]
    val year = form.controls[expiryYear.input]

    fun state(
        m: TextCell,
        y: TextCell,
    ) = EditorItem.DateMonthYear.State(
        month = month.model(m),
        year = year.model(y),
        onClick = {
            val route = registerRouteResultReceiver(
                DatePickerRoute(DatePickerRoute.Args(month = m.text.toIntOrNull(), year = y.text.toIntOrNull())),
            ) { result ->
                // A sync can update either control while the picker covers the form.
                if (result is DatePickerResult.Confirm && month.sink.value == m && year.sink.value == y) {
                    val (monthValue, yearValue) = result.toMonthAndYearStrings()
                    month.setText(monthValue)
                    year.setText(yearValue)
                }
            }
            navigate(NavigationIntent.NavigateToRoute(route))
        },
    )
    val flow = combine(month.sink, year.sink, ::state).persistingStateIn(
        scope = screenScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = state(month.sink.value, year.sink.value),
    )
    return EditorItem.DateMonthYear(
        id = expiryMonth.controlId,
        label = translate(Res.string.expiry_date),
        state = flow,
    )
}
