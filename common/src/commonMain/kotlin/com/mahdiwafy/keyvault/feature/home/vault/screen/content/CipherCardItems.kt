package com.mahdiwafy.keyvault.feature.home.vault.screen.content

import androidx.compose.material.icons.outlined.Key
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.BarcodeImageFormat
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.GlobalShortcutKey
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.placeholder.create
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.feature.barcodetype.BarcodeTypeRoute
import com.mahdiwafy.keyvault.feature.barcodetype.createBarcodeTypeHistoryKey
import com.mahdiwafy.keyvault.feature.home.vault.component.formatCardNumber
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.feature.home.vault.model.Visibility
import com.mahdiwafy.keyvault.feature.home.vault.screen.verify
import com.mahdiwafy.keyvault.feature.largetype.LargeTypeRoute
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.keyboard.KeyShortcut
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.send.action.createSendActionOrNull
import com.mahdiwafy.keyvault.feature.send.action.createShareAction
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.buildContextItems
import kotlinx.coroutines.flow.flow

/** The card of [cipher]: its number, dates and code. */
internal fun RememberStateFlowScope.cipherCardItems(
    context: CipherContentContext,
    cipher: DSecret,
) = flow<VaultViewItem> {
    val services = context.services
    val display = context.display
    val secrecy = context.secrecy
    val cipherCard = cipher.card ?: return@flow
    val model = createCardItem(
        copy = context.copy,
        cryptoGenerator = services.cryptoGenerator,
        cipherLocalId = cipher.id,
        copyShortcut = display.shortcut(
            KeyShortcut(
                GlobalShortcutKey.C,
                isCtrlPressed = true,
            ),
        ),
        id = display.id("card"),
        verify = secrecy.secretVerify(),
        visibility = secrecy.concealedVisibility(),
        name = cipher.name,
        data = cipherCard,
    )
    emit(model)
    val cipherCardFromYear = cipherCard.fromYear
    val cipherCardFromMonth = cipherCard.fromMonth
    if (cipherCardFromYear != null || cipherCardFromMonth != null) {
        val item = createExpDate(
            copy = context.copy,
            id = display.id("card.from_date"),
            title = translate(Res.string.card_valid_from),
            year = cipherCardFromYear,
            month = cipherCardFromMonth,
            elevated = true,
        )
        emit(item)
    }
    val cipherCardExpYear = cipherCard.expYear
    val cipherCardExpMonth = cipherCard.expMonth
    if (cipherCardExpYear != null || cipherCardExpMonth != null) {
        val item = createExpDate(
            copy = context.copy,
            id = display.id("card.exp_date"),
            title = translate(Res.string.card_valid_to),
            year = cipherCardExpYear,
            month = cipherCardExpMonth,
            elevated = true,
        )
        emit(item)
    }
    val cipherCardCode = cipherCard.code
    if (cipherCardCode != null) {
        val cvv = create(
            copy = context.copy,
            cryptoGenerator = services.cryptoGenerator,
            cipherLocalId = cipher.id,
            id = display.id("card.cvv"),
            accountId = context.account.id,
            title = translate(Res.string.vault_view_card_cvv_label),
            value = cipherCardCode,
            shortcut = display.shortcut(
                KeyShortcut(
                    GlobalShortcutKey.C,
                    isCtrlPressed = true,
                    isShiftPressed = true,
                ),
            ),
            verify = secrecy.secretVerify(),
            visibility = secrecy.secretVisibility(),
            monospace = true,
            elevated = true,
        )
        emit(cvv)
    }
}

private suspend fun RememberStateFlowScope.createCardItem(
    copy: CopyText,
    cryptoGenerator: CryptoGenerator,
    cipherLocalId: String,
    copyShortcut: KeyShortcut?,
    id: String,
    verify: ((() -> Unit) -> Unit)? = null,
    visibility: Visibility,
    name: String,
    data: DSecret.Card,
): VaultViewItem {
    val dropdown = buildContextItems {
        section {
            this += copy.FlatItemAction(
                id = "cipher.card.$id.copyNumber",
                title = Res.string.copy_card_number.wrap(),
                value = data.number,
                shortcut = copyShortcut,
                hidden = visibility.concealed,
                type = CopyText.Type.CARD_NUMBER,
            )?.verify(verify)
            this += copy.FlatItemAction(
                id = "cipher.card.$id.copyCardholderName",
                title = Res.string.copy_cardholder_name.wrap(),
                value = data.cardholderName,
                type = CopyText.Type.CARD_CARDHOLDER_NAME,
            )
        }
        section {
            val cardNumber = data.number
            if (cardNumber != null) {
                val formattedCardNumber = formatCardNumber(cardNumber)
                this += LargeTypeRoute.showInLargeTypeActionOrNull(
                    translator = this@createCardItem,
                    text = formattedCardNumber,
                    split = true,
                    navigate = ::navigate,
                )?.verify(verify)
                this += LargeTypeRoute.showInLargeTypeActionAndLockOrNull(
                    translator = this@createCardItem,
                    text = formattedCardNumber,
                    split = true,
                    navigate = ::navigate,
                )?.verify(verify)
                this += BarcodeTypeRoute.showInBarcodeTypeActionOrNull(
                    translator = this@createCardItem,
                    data = cardNumber,
                    format = BarcodeImageFormat.QR_CODE,
                    historyKey = createBarcodeTypeHistoryKey(
                        cryptoGenerator = cryptoGenerator,
                        cipherLocalId = cipherLocalId,
                        value = cardNumber,
                    ),
                    navigate = ::navigate,
                )?.verify(verify)
                this += createShareAction(
                    translator = this@createCardItem,
                    text = cardNumber,
                    navigate = ::navigate,
                )?.verify(verify)
                this += createSendActionOrNull(
                    translator = this@createCardItem,
                    name = name,
                    text = cardNumber,
                    navigate = ::navigate,
                )?.verify(verify)
            }
        }
    }
    return VaultViewItem.Card(
        id = id,
        data = data,
        dropdown = dropdown,
        visibility = visibility,
        elevation = 1.dp,
    )
}
