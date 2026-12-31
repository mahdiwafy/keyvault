package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.common.model.AutofillTarget
import com.mahdiwafy.keyvault.common.model.GeneratorContext
import com.mahdiwafy.keyvault.feature.home.vault.add.AddRoute

actual class AutofillActArgs(
    val autofillTarget: AutofillTarget? = null,
)

actual class AutofillSaveActArgs

actual val AppMode.autofillTarget: AutofillTarget?
    get() = when (this) {
        is AppMode.Pick -> args.autofillTarget
        else -> null
    }

actual val AppMode.generatorTarget: GeneratorContext
    get() = GeneratorContext(
        host = null,
    )

actual fun AddRoute.Args.Autofill.Companion.leof(
    source: AutofillSaveActArgs,
): AddRoute.Args.Autofill = AddRoute.Args.Autofill()

actual fun AddRoute.Args.Autofill.Companion.leof(
    source: AutofillActArgs,
): AddRoute.Args.Autofill = AddRoute.Args.Autofill()
