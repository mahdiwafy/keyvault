package com.mahdiwafy.keyvault.keyvault.test

import com.mahdiwafy.keyvault.common.service.backup.FixedDateFormatter
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import kotlinx.datetime.LocalDate

/** Tells a formatted medium date, `medium:YYYY-MM-DD`, from the stored text. */
internal val MediumDateFormatter: DateFormatter = object : DateFormatter by FixedDateFormatter {
    override fun formatDateMedium(date: LocalDate): String = "medium:$date"
}
