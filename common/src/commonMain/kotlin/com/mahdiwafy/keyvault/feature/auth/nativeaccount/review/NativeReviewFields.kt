package com.mahdiwafy.keyvault.feature.auth.nativeaccount.review

import com.mahdiwafy.keyvault.common.model.titleH
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.formatDateOrRaw
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.SHORT_ID_LENGTH
import com.mahdiwafy.keyvault.feature.nativeaccount.body.AttachmentValue
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.toDomain
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.additem_auth_reprompt_title
import com.mahdiwafy.keyvault.res.additem_type_secure_note_title
import com.mahdiwafy.keyvault.res.address1
import com.mahdiwafy.keyvault.res.address2
import com.mahdiwafy.keyvault.res.address3
import com.mahdiwafy.keyvault.res.attachment
import com.mahdiwafy.keyvault.res.attachments
import com.mahdiwafy.keyvault.res.bank_account_bank_name
import com.mahdiwafy.keyvault.res.bank_account_branch_number
import com.mahdiwafy.keyvault.res.bank_account_iban
import com.mahdiwafy.keyvault.res.bank_account_name_on_account
import com.mahdiwafy.keyvault.res.bank_account_number
import com.mahdiwafy.keyvault.res.bank_account_phone
import com.mahdiwafy.keyvault.res.bank_account_pin
import com.mahdiwafy.keyvault.res.bank_account_routing_number
import com.mahdiwafy.keyvault.res.bank_account_swift_code
import com.mahdiwafy.keyvault.res.bank_account_type
import com.mahdiwafy.keyvault.res.card_cvv
import com.mahdiwafy.keyvault.res.card_expiry_month
import com.mahdiwafy.keyvault.res.card_expiry_year
import com.mahdiwafy.keyvault.res.card_number
import com.mahdiwafy.keyvault.res.card_type
import com.mahdiwafy.keyvault.res.cardholder_name
import com.mahdiwafy.keyvault.res.cipher_links_outgoing_title
import com.mahdiwafy.keyvault.res.cipher_type_environment
import com.mahdiwafy.keyvault.res.cipher_type_gpg_key
import com.mahdiwafy.keyvault.res.cipher_type_ssh_key
import com.mahdiwafy.keyvault.res.city
import com.mahdiwafy.keyvault.res.company
import com.mahdiwafy.keyvault.res.country
import com.mahdiwafy.keyvault.res.created
import com.mahdiwafy.keyvault.res.custom_field
import com.mahdiwafy.keyvault.res.custom_fields
import com.mahdiwafy.keyvault.res.date_of_birth
import com.mahdiwafy.keyvault.res.drivers_license_class
import com.mahdiwafy.keyvault.res.drivers_license_issuing_state
import com.mahdiwafy.keyvault.res.email
import com.mahdiwafy.keyvault.res.expiration_date
import com.mahdiwafy.keyvault.res.expiry_date
import com.mahdiwafy.keyvault.res.favorite
import com.mahdiwafy.keyvault.res.field_type_boolean
import com.mahdiwafy.keyvault.res.field_type_linked
import com.mahdiwafy.keyvault.res.field_type_text
import com.mahdiwafy.keyvault.res.field_type_text_concealed
import com.mahdiwafy.keyvault.res.folder
import com.mahdiwafy.keyvault.res.generic_name
import com.mahdiwafy.keyvault.res.identity_first_name
import com.mahdiwafy.keyvault.res.identity_last_name
import com.mahdiwafy.keyvault.res.identity_middle_name
import com.mahdiwafy.keyvault.res.identity_title
import com.mahdiwafy.keyvault.res.ignored_alerts
import com.mahdiwafy.keyvault.res.issue_date
import com.mahdiwafy.keyvault.res.issuing_authority
import com.mahdiwafy.keyvault.res.issuing_country
import com.mahdiwafy.keyvault.res.license_number
import com.mahdiwafy.keyvault.res.native_review_archived_date
import com.mahdiwafy.keyvault.res.native_review_copies
import com.mahdiwafy.keyvault.res.native_review_deleted_date
import com.mahdiwafy.keyvault.res.native_review_icon
import com.mahdiwafy.keyvault.res.native_review_moved_from
import com.mahdiwafy.keyvault.res.native_review_password_modified
import com.mahdiwafy.keyvault.res.no
import com.mahdiwafy.keyvault.res.none
import com.mahdiwafy.keyvault.res.notes
import com.mahdiwafy.keyvault.res.one_time_password_authenticator_key
import com.mahdiwafy.keyvault.res.passkey
import com.mahdiwafy.keyvault.res.passkeys
import com.mahdiwafy.keyvault.res.passport_birth_place
import com.mahdiwafy.keyvault.res.passport_national_identification_number
import com.mahdiwafy.keyvault.res.passport_nationality
import com.mahdiwafy.keyvault.res.passport_number
import com.mahdiwafy.keyvault.res.passport_sex
import com.mahdiwafy.keyvault.res.passport_type
import com.mahdiwafy.keyvault.res.password
import com.mahdiwafy.keyvault.res.passwordhistory_header_title
import com.mahdiwafy.keyvault.res.phone
import com.mahdiwafy.keyvault.res.postal_code
import com.mahdiwafy.keyvault.res.ssn
import com.mahdiwafy.keyvault.res.state
import com.mahdiwafy.keyvault.res.tag
import com.mahdiwafy.keyvault.res.tags
import com.mahdiwafy.keyvault.res.type
import com.mahdiwafy.keyvault.res.unknown
import com.mahdiwafy.keyvault.res.uri
import com.mahdiwafy.keyvault.res.uris
import com.mahdiwafy.keyvault.res.username
import com.mahdiwafy.keyvault.res.yes
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Instant

private val fieldLabels = mapOf(
    "/archivedDate" to Res.string.native_review_archived_date,
    "/attachments" to Res.string.attachments,
    "/bankAccount/accountNumber" to Res.string.bank_account_number,
    "/bankAccount/accountType" to Res.string.bank_account_type,
    "/bankAccount/bankContactPhone" to Res.string.bank_account_phone,
    "/bankAccount/bankName" to Res.string.bank_account_bank_name,
    "/bankAccount/branchNumber" to Res.string.bank_account_branch_number,
    "/bankAccount/iban" to Res.string.bank_account_iban,
    "/bankAccount/nameOnAccount" to Res.string.bank_account_name_on_account,
    "/bankAccount/pin" to Res.string.bank_account_pin,
    "/bankAccount/routingNumber" to Res.string.bank_account_routing_number,
    "/bankAccount/swiftCode" to Res.string.bank_account_swift_code,
    "/card/brand" to Res.string.card_type,
    "/card/cardholderName" to Res.string.cardholder_name,
    "/card/code" to Res.string.card_cvv,
    "/card/expMonth" to Res.string.card_expiry_month,
    "/card/expYear" to Res.string.card_expiry_year,
    "/card/number" to Res.string.card_number,
    "/copies" to Res.string.native_review_copies,
    "/createdDate" to Res.string.created,
    "/customIcon" to Res.string.native_review_icon,
    "/deletedDate" to Res.string.native_review_deleted_date,
    "/driversLicense/dateOfBirth" to Res.string.date_of_birth,
    "/driversLicense/expirationDate" to Res.string.expiry_date,
    "/driversLicense/firstName" to Res.string.identity_first_name,
    "/driversLicense/issueDate" to Res.string.issue_date,
    "/driversLicense/issuingAuthority" to Res.string.issuing_authority,
    "/driversLicense/issuingCountry" to Res.string.issuing_country,
    "/driversLicense/issuingState" to Res.string.drivers_license_issuing_state,
    "/driversLicense/lastName" to Res.string.identity_last_name,
    "/driversLicense/licenseClass" to Res.string.drivers_license_class,
    "/driversLicense/licenseNumber" to Res.string.license_number,
    "/driversLicense/middleName" to Res.string.identity_middle_name,
    "/environment" to Res.string.cipher_type_environment,
    "/expiredDate" to Res.string.expiration_date,
    "/favorite" to Res.string.favorite,
    "/fields" to Res.string.custom_fields,
    "/folderId" to Res.string.folder,
    "/gpgKey" to Res.string.cipher_type_gpg_key,
    "/iconImage" to Res.string.native_review_icon,
    "/identity/address1" to Res.string.address1,
    "/identity/address2" to Res.string.address2,
    "/identity/address3" to Res.string.address3,
    "/identity/city" to Res.string.city,
    "/identity/company" to Res.string.company,
    "/identity/country" to Res.string.country,
    "/identity/email" to Res.string.email,
    "/identity/firstName" to Res.string.identity_first_name,
    "/identity/lastName" to Res.string.identity_last_name,
    "/identity/licenseNumber" to Res.string.license_number,
    "/identity/middleName" to Res.string.identity_middle_name,
    "/identity/passportNumber" to Res.string.passport_number,
    "/identity/phone" to Res.string.phone,
    "/identity/postalCode" to Res.string.postal_code,
    "/identity/ssn" to Res.string.ssn,
    "/identity/state" to Res.string.state,
    "/identity/title" to Res.string.identity_title,
    "/identity/username" to Res.string.username,
    "/ignoredAlerts" to Res.string.ignored_alerts,
    "/links" to Res.string.cipher_links_outgoing_title,
    "/login/fido2Credentials" to Res.string.passkeys,
    "/login/password" to Res.string.password,
    "/login/passwordRevisionDate" to Res.string.native_review_password_modified,
    "/login/totp" to Res.string.one_time_password_authenticator_key,
    "/login/uris" to Res.string.uris,
    "/login/username" to Res.string.username,
    "/movedFrom" to Res.string.native_review_moved_from,
    "/name" to Res.string.generic_name,
    "/notes" to Res.string.notes,
    "/passport/birthPlace" to Res.string.passport_birth_place,
    "/passport/dateOfBirth" to Res.string.date_of_birth,
    "/passport/expirationDate" to Res.string.expiry_date,
    "/passport/givenName" to Res.string.identity_first_name,
    "/passport/issueDate" to Res.string.issue_date,
    "/passport/issuingAuthority" to Res.string.issuing_authority,
    "/passport/issuingCountry" to Res.string.issuing_country,
    "/passport/nationalIdentificationNumber" to Res.string.passport_national_identification_number,
    "/passport/nationality" to Res.string.passport_nationality,
    "/passport/passportNumber" to Res.string.passport_number,
    "/passport/passportType" to Res.string.passport_type,
    "/passport/sex" to Res.string.passport_sex,
    "/passport/surname" to Res.string.identity_last_name,
    "/passwordHistory" to Res.string.passwordhistory_header_title,
    "/reprompt" to Res.string.additem_auth_reprompt_title,
    "/secureNote" to Res.string.additem_type_secure_note_title,
    "/sshKey" to Res.string.cipher_type_ssh_key,
    "/tags" to Res.string.tags,
    "/type" to Res.string.type,
)

private val elementLabels = mapOf(
    "/copies" to Res.string.native_review_copies,
    "/attachments" to Res.string.attachment,
    "/fields" to Res.string.custom_field,
    "/ignoredAlerts" to Res.string.ignored_alerts,
    "/links" to Res.string.cipher_links_outgoing_title,
    "/login/fido2Credentials" to Res.string.passkey,
    "/login/uris" to Res.string.uri,
    "/passwordHistory" to Res.string.passwordhistory_header_title,
    "/tags" to Res.string.tag,
)

/** A list's own path describes its order. Each child is named after one element, without its id. */
internal fun reviewFieldLabel(path: String): StringResource =
    fieldLabels[path] ?: elementLabels[path.substringBeforeLast('/')] ?: Res.string.unknown

internal fun JsonObject?.reviewField(key: String): String? =
    (this?.get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content

private fun BitwardenCipher.Field.Type.label() = when (this) {
    BitwardenCipher.Field.Type.Text -> Res.string.field_type_text
    BitwardenCipher.Field.Type.Hidden -> Res.string.field_type_text_concealed
    BitwardenCipher.Field.Type.Boolean -> Res.string.field_type_boolean
    BitwardenCipher.Field.Type.Linked -> Res.string.field_type_linked
}

private inline fun JsonObject?.reviewUri(label: (StringResource) -> String): String? {
    val uri = reviewField("uri") ?: return null
    val name = reviewField("match")
    val match = BitwardenCipher.Login.Uri.MatchType.entries.firstOrNull { it.name == name }
    val title = if (name != null && match == null) Res.string.unknown else match?.toDomain().titleH()
    return uri + "\n" + label(title)
}

private inline fun JsonObject?.reviewCustomField(
    join: (String, String) -> String,
    label: (StringResource) -> String,
): String? {
    val typeName = reviewField("type")
    val type = BitwardenCipher.Field.Type.entries.firstOrNull { it.name == typeName } ?: return null
    val target = if (type == BitwardenCipher.Field.Type.Linked) {
        val linkName = reviewField("linkedId")
        val link = BitwardenCipher.Field.LinkedId.entries.firstOrNull { it.name == linkName }
        label(link?.toDomain()?.titleH() ?: Res.string.unknown)
    } else {
        reviewField("value")
    }
    val typeLabel = label(type.label())
    val heading = reviewField("name")?.let { join(it, typeLabel) } ?: typeLabel
    return listOfNotNull(heading, target).joinToString("\n")
}

private inline fun JsonElement.reviewFolder(
    folders: Map<String, String>,
    join: (String, String) -> String,
    label: (StringResource) -> String,
): String? {
    if (this !is JsonPrimitive || !isString) return null
    return folders[content] ?: join(label(Res.string.unknown), content.take(SHORT_ID_LENGTH))
}

private fun String.reviewDate(dates: DateFormatter): String =
    Instant.parseOrNull(this)?.let(dates::formatDateTimeWithSeconds) ?: this

private inline fun JsonPrimitive.reviewValue(
    path: String,
    dates: DateFormatter,
    label: (StringResource) -> String,
): String = when {
    this is JsonNull -> ""

    !isString && booleanOrNull != null -> label(if (booleanOrNull == true) Res.string.yes else Res.string.no)

    path == "/reprompt" -> when (content) {
        BitwardenCipher.RepromptType.None.name -> label(Res.string.none)
        BitwardenCipher.RepromptType.Password.name -> label(Res.string.password)
        else -> label(Res.string.unknown)
    }

    path in reviewDatePaths -> content.reviewDate(dates)

    path in reviewCalendarDates -> dates.formatDateOrRaw(content)

    else -> content
}

private val reviewCalendarDates = setOf(
    "/driversLicense/dateOfBirth",
    "/driversLicense/expirationDate",
    "/driversLicense/issueDate",
    "/passport/dateOfBirth",
    "/passport/expirationDate",
    "/passport/issueDate",
)

private val reviewDatePaths = setOf(
    "/createdDate",
    "/archivedDate",
    "/deletedDate",
    "/expiredDate",
    "/login/passwordRevisionDate",
)

internal inline fun reviewText(
    path: String,
    value: JsonElement,
    folders: Map<String, String>,
    dates: DateFormatter,
    join: (String, String) -> String,
    label: (StringResource) -> String,
): String? {
    val details = value as? JsonObject
    return when {
        path == "/folderId" -> value.reviewFolder(folders, join, label)

        path == "/sshKey" || path == "/gpgKey" -> details.reviewField("fingerprint")

        path.startsWith("/login/fido2Credentials/") -> listOfNotNull(
            label(Res.string.passkey),
            details.reviewField("rpId"),
            details.reviewField("userName"),
            details.reviewField("creationDate")?.reviewDate(dates),
        ).reduce { first, second -> join(first, second) }

        path.startsWith("/attachments/") -> AttachmentValue.read(value)?.name

        path.startsWith("/login/uris/") -> details.reviewUri(label)

        path.startsWith("/tags/") -> details.reviewField("name")

        path.startsWith("/passwordHistory/") -> details.reviewField("password")

        path.startsWith("/fields/") -> details.reviewCustomField(join, label)

        value is JsonPrimitive -> value.reviewValue(path, dates, label)

        // Never fall back to raw JSON for unknown objects.
        else -> null
    }
}
