package com.mahdiwafy.keyvault.feature.browser.approval

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.browserextension.protocol.BrowserCardTargets
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.card_cvv
import com.mahdiwafy.keyvault.res.card_expiry_month
import com.mahdiwafy.keyvault.res.card_expiry_year
import com.mahdiwafy.keyvault.res.card_number
import com.mahdiwafy.keyvault.res.card_type
import com.mahdiwafy.keyvault.res.cardholder_name
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BrowserCardRecipients(targets: BrowserCardTargets) {
    val recipients = listOfNotNull(
        targets.number to stringResource(Res.string.card_number),
        targets.brand?.let { it to stringResource(Res.string.card_type) },
        targets.name?.let { it to stringResource(Res.string.cardholder_name) },
        targets.month?.let { it to stringResource(Res.string.card_expiry_month) },
        targets.year?.let { it to stringResource(Res.string.card_expiry_year) },
        targets.code?.let { it to stringResource(Res.string.card_cvv) },
    )
    recipients.groupBy({ it.first }, { it.second }).forEach { (origin, fields) ->
        Spacer(modifier = Modifier.height(8.dp))
        BrowserApprovalNote(origin)
        BrowserApprovalNote(fields.joinToString())
    }
}
