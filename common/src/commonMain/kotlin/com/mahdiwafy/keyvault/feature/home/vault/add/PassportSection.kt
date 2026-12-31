package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.common.model.create.birthPlace
import com.mahdiwafy.keyvault.common.model.create.dateOfBirth
import com.mahdiwafy.keyvault.common.model.create.expirationDate
import com.mahdiwafy.keyvault.common.model.create.givenName
import com.mahdiwafy.keyvault.common.model.create.issueDate
import com.mahdiwafy.keyvault.common.model.create.issuingAuthority
import com.mahdiwafy.keyvault.common.model.create.issuingCountry
import com.mahdiwafy.keyvault.common.model.create.nationalIdentificationNumber
import com.mahdiwafy.keyvault.common.model.create.nationality
import com.mahdiwafy.keyvault.common.model.create.passport
import com.mahdiwafy.keyvault.common.model.create.passportNumber
import com.mahdiwafy.keyvault.common.model.create.passportType
import com.mahdiwafy.keyvault.common.model.create.sex
import com.mahdiwafy.keyvault.common.model.create.surname
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.feature.editor.model.EditorItem
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.res.*

internal val passportFields = listOf(
    VaultFieldSpec(
        "passport.givenName",
        Res.string.identity_first_name,
        CreateRequest.passport.givenName,
    ) { it.passport?.givenName },
    VaultFieldSpec(
        "passport.surname",
        Res.string.identity_last_name,
        CreateRequest.passport.surname,
    ) { it.passport?.surname },
    VaultFieldSpec(
        "passport.dateOfBirth",
        Res.string.date_of_birth,
        CreateRequest.passport.dateOfBirth,
        VaultFieldSpec.Kind.Date,
    ) { it.passport?.dateOfBirth },
    VaultFieldSpec(
        "passport.sex",
        Res.string.passport_sex,
        CreateRequest.passport.sex,
    ) { it.passport?.sex },
    VaultFieldSpec(
        "passport.birthPlace",
        Res.string.passport_birth_place,
        CreateRequest.passport.birthPlace,
    ) { it.passport?.birthPlace },
    VaultFieldSpec(
        "passport.nationality",
        Res.string.passport_nationality,
        CreateRequest.passport.nationality,
    ) { it.passport?.nationality },
    VaultFieldSpec(
        "passport.passportNumber",
        Res.string.passport_number,
        CreateRequest.passport.passportNumber,
        VaultFieldSpec.Kind.Code,
    ) { it.passport?.passportNumber },
    VaultFieldSpec(
        "passport.passportType",
        Res.string.passport_type,
        CreateRequest.passport.passportType,
        VaultFieldSpec.Kind.Code,
    ) { it.passport?.passportType },
    VaultFieldSpec(
        "passport.nationalIdentificationNumber",
        Res.string.passport_national_identification_number,
        CreateRequest.passport.nationalIdentificationNumber,
        VaultFieldSpec.Kind.Code,
    ) { it.passport?.nationalIdentificationNumber },
    VaultFieldSpec(
        "passport.issuingCountry",
        Res.string.issuing_country,
        CreateRequest.passport.issuingCountry,
    ) { it.passport?.issuingCountry },
    VaultFieldSpec(
        "passport.issuingAuthority",
        Res.string.issuing_authority,
        CreateRequest.passport.issuingAuthority,
    ) { it.passport?.issuingAuthority },
    VaultFieldSpec(
        "passport.issueDate",
        Res.string.issue_date,
        CreateRequest.passport.issueDate,
        VaultFieldSpec.Kind.Date,
    ) { it.passport?.issueDate },
    VaultFieldSpec(
        "passport.expirationDate",
        Res.string.expiration_date,
        CreateRequest.passport.expirationDate,
        VaultFieldSpec.Kind.Date,
    ) { it.passport?.expirationDate },
)

internal suspend fun RememberStateFlowScope.producePassportSection(
    form: VaultForm,
    args: AddRoute.Args,
    dateFormatter: DateFormatter,
): List<EditorItem> = passportFields.flatMap { field ->
    if (field.kind == VaultFieldSpec.Kind.Date) {
        listOf(dateItem(form, field, dateFormatter))
    } else {
        textItems(form, args, field)
    }
}
