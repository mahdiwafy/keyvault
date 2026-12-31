package com.mahdiwafy.keyvault.feature.editor

import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.presentation.editor.ValidationIssue
import com.mahdiwafy.keyvault.presentation.editor.ValidationResult
import com.mahdiwafy.keyvault.res.*
import org.jetbrains.compose.resources.StringResource

internal class FieldRule<T>(
    val message: StringResource,
    val severity: ValidationIssue.Severity = ValidationIssue.Severity.Error,
    val invalid: (T) -> Boolean,
)

internal fun requiredText() = FieldRule<String>(Res.string.error_must_not_be_blank) { it.isBlank() }

/** Resolve resources once. A save, including a keyboard shortcut, must validate synchronously. */
internal suspend fun <D> FieldBindings<D>.validator(
    scope: TranslatorScope,
    additional: (D) -> List<ValidationIssue> = { emptyList() },
): (D) -> ValidationResult {
    val checks = fields.flatMap { it.checks(scope) }
    return { input -> ValidationResult(checks.mapNotNull { it(input) } + additional(input)) }
}

private suspend fun <D, T> FieldSpec<D, T>.checks(scope: TranslatorScope): List<(D) -> ValidationIssue?> =
    rules.map { rule ->
        val issue = ValidationIssue(id, scope.translate(label), scope.translate(rule.message), rule.severity)
        val check: (D) -> ValidationIssue? = { input -> issue.takeIf { rule.invalid(read(input)) } }
        check
    }

internal suspend fun <D> FieldSpec<D, String>.validationError(
    scope: TranslatorScope,
    text: String,
): String? {
    if (text.isEmpty()) return null
    val error = rules.firstOrNull { it.severity == ValidationIssue.Severity.Error && it.invalid(text) }
    return error?.let { scope.translate(it.message) }
}
