package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Premium
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_premium_membership_active_title
import com.mahdiwafy.keyvault.res.pref_item_premium_membership_included_note
import com.mahdiwafy.keyvault.res.pref_item_premium_membership_relay_note
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.SimpleNote
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource

/**
 * Premium is sold on the website, so there are no
 * store products to list; show the premium status.
 */
fun settingSubscriptionsWebProvider(
    getPurchased: GetPurchased,
): SettingComponent = getPurchased()
    .map { premium ->
        SettingIi(
            search = SettingIi.Search(
                group = "subscription",
                tokens = listOf(
                    "subscription",
                    "premium",
                ),
            ),
        ) {
            SettingSubscriptionsWeb(
                premium = premium,
            )
        }
    }

@Composable
private fun SettingSubscriptionsWeb(
    premium: Premium,
) {
    LocalSettingPaneComponents.current.KgBlock {
        SettingSubscriptionsHeader()
        when (premium) {
            Premium.PURCHASED -> FlatSimpleNote(
                text = stringResource(Res.string.pref_item_premium_membership_active_title),
                type = SimpleNote.Type.OK,
            )

            Premium.INCLUDED -> if (CurrentPlatform is Platform.Mobile.Android) {
                FlatSimpleNote(
                    text = stringResource(Res.string.pref_item_premium_membership_relay_note),
                    type = SimpleNote.Type.INFO,
                )
            } else {
                Icon(
                    modifier = Modifier
                        .padding(horizontal = Dimens.textHorizontalPadding),
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = LocalContentColor.current.combineAlpha(alpha = MediumEmphasisAlpha),
                )
                Spacer(
                    modifier = Modifier
                        .height(16.dp),
                )
                Text(
                    modifier = Modifier
                        .padding(horizontal = Dimens.textHorizontalPadding),
                    text = stringResource(Res.string.pref_item_premium_membership_included_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalContentColor.current.combineAlpha(alpha = MediumEmphasisAlpha),
                )
            }

            Premium.NONE -> {
                // Do nothing
            }
        }
    }
}
