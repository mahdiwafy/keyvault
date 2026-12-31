package com.mahdiwafy.keyvault.feature.auth.keyvault.pairing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.provider.keyvault.enroll.KeyVaultPairingError
import com.mahdiwafy.keyvault.provider.keyvault.enroll.KeyVaultPairingNotice
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_pairing_done_unconfirmed_text
import com.mahdiwafy.keyvault.res.app_link_pairing_error_already_linked
import com.mahdiwafy.keyvault.res.app_link_pairing_error_cancelled
import com.mahdiwafy.keyvault.res.app_link_pairing_error_expired
import com.mahdiwafy.keyvault.res.app_link_pairing_error_failed
import com.mahdiwafy.keyvault.res.app_link_pairing_error_invalid_code
import com.mahdiwafy.keyvault.res.app_link_pairing_error_linked_together
import com.mahdiwafy.keyvault.res.app_link_pairing_error_mismatch
import com.mahdiwafy.keyvault.res.app_link_pairing_error_network
import com.mahdiwafy.keyvault.res.app_link_pairing_error_peer_update_required
import com.mahdiwafy.keyvault.res.app_link_pairing_error_rejected
import com.mahdiwafy.keyvault.res.app_link_pairing_error_too_large
import com.mahdiwafy.keyvault.res.app_link_pairing_error_update_required
import com.mahdiwafy.keyvault.res.app_link_pairing_error_wrong_kind
import com.mahdiwafy.keyvault.res.app_link_pairing_failed_title
import com.mahdiwafy.keyvault.res.native_pair_done_history_full
import com.mahdiwafy.keyvault.res.native_pair_done_unconfirmed_history_full
import com.mahdiwafy.keyvault.res.native_pair_premium_required
import com.mahdiwafy.keyvault.ui.theme.Dimens
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The text that explains why a pairing failed. */
val KeyVaultPairingError.textRes: StringResource
    get() = when (this) {
        KeyVaultPairingError.EXPIRED -> Res.string.app_link_pairing_error_expired
        KeyVaultPairingError.REJECTED -> Res.string.app_link_pairing_error_rejected
        KeyVaultPairingError.MISMATCH -> Res.string.app_link_pairing_error_mismatch
        KeyVaultPairingError.UPDATE_REQUIRED -> Res.string.app_link_pairing_error_update_required
        KeyVaultPairingError.PEER_UPDATE_REQUIRED -> Res.string.app_link_pairing_error_peer_update_required
        KeyVaultPairingError.NETWORK -> Res.string.app_link_pairing_error_network
        KeyVaultPairingError.CANCELLED -> Res.string.app_link_pairing_error_cancelled
        KeyVaultPairingError.INVALID_CODE -> Res.string.app_link_pairing_error_invalid_code
        KeyVaultPairingError.WRONG_KIND -> Res.string.app_link_pairing_error_wrong_kind
        KeyVaultPairingError.RELAY_PREMIUM_REQUIRED -> Res.string.native_pair_premium_required
        KeyVaultPairingError.ALREADY_LINKED -> Res.string.app_link_pairing_error_already_linked
        KeyVaultPairingError.LINKED_TOGETHER -> Res.string.app_link_pairing_error_linked_together
        KeyVaultPairingError.TOO_LARGE -> Res.string.app_link_pairing_error_too_large
        KeyVaultPairingError.FAILED -> Res.string.app_link_pairing_error_failed
    }

/** The text that a pairing adds to its end. */
val KeyVaultPairingNotice.textRes: StringResource
    get() = when (this) {
        KeyVaultPairingNotice.UNHEARD -> Res.string.app_link_pairing_done_unconfirmed_text
        KeyVaultPairingNotice.HISTORY_FULL -> Res.string.native_pair_done_history_full
        KeyVaultPairingNotice.UNHEARD_HISTORY_FULL -> Res.string.native_pair_done_unconfirmed_history_full
    }

/**
 * Why a pairing failed, as the passkey screens say it: a warning, a title, what went
 * wrong, and the way on.
 *
 * @param message what went wrong, from the cause; the text of the [error] if `null`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PairingErrorPanel(
    error: KeyVaultPairingError,
    message: String?,
    actionText: String,
    onAction: (() -> Unit)?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.textHorizontalPadding),
    ) {
        Icon(
            modifier = Modifier
                .size(48.dp),
            imageVector = Icons.Outlined.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
        )
        Spacer(Modifier.height(24.dp))
        Text(
            modifier = Modifier
                .fillMaxWidth(),
            text = stringResource(Res.string.app_link_pairing_failed_title),
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            modifier = Modifier
                .fillMaxWidth(),
            text = message ?: stringResource(error.textRes),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (onAction != null) {
            Spacer(Modifier.height(16.dp))
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    shapes = ButtonDefaults.shapes(),
                    onClick = onAction,
                ) {
                    Text(
                        text = actionText,
                    )
                }
            }
        }
    }
}
