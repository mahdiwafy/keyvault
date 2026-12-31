package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetVaultPersist
import com.mahdiwafy.keyvault.common.usecase.PutVaultPersist
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.SimpleNote
import com.mahdiwafy.keyvault.ui.icons.KeyVaultStoredKey
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingVaultPersistProvider(
    koinScope: Scope,
) = settingVaultPersistProvider(
    getVaultPersist = koinScope.get(),
    putVaultPersist = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingVaultPersistProvider(
    getVaultPersist: GetVaultPersist,
    putVaultPersist: PutVaultPersist,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getVaultPersist().map { persist ->
    val onCheckedChange = { shouldPersist: Boolean ->
        putVaultPersist(shouldPersist)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "lock",
            tokens = listOf(
                "vault",
                "lock",
                "persist",
                "disk",
            ),
        ),
    ) {
        SettingVaultPersist(
            checked = persist,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingVaultPersist(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    val icon = if (checked) Icons.Outlined.KeyVaultStoredKey else Icons.Outlined.Key
    val secondaryIcon = if (checked) null else Icons.Outlined.Storage
    val text = if (checked) {
        stringResource(Res.string.pref_item_persist_vault_key_text_on)
    } else {
        stringResource(Res.string.pref_item_persist_vault_key_text_off)
    }
    LocalSettingPaneComponents.current.KgSwitch(
        icon = icon,
        subIcon = secondaryIcon,
        title = stringResource(Res.string.pref_item_persist_vault_key_title),
        text = text,
        footer = {
            ExpandedIfNotEmpty(
                valueOrNull = Unit.takeIf { checked },
            ) {
                val platformHasWatch = CurrentPlatform.hasWatch()
                if (platformHasWatch) {
                    Text(
                        modifier = Modifier
                            .padding(
                                top = 8.dp,
                                bottom = 8.dp,
                            ),
                        color = Color.White
                            .combineAlpha(MediumEmphasisAlpha),
                        text = stringResource(Res.string.pref_item_persist_vault_key_note),
                    )
                    return@ExpandedIfNotEmpty
                }

                FlatSimpleNote(
                    modifier = Modifier
                        .padding(
                            top = 8.dp,
                            bottom = 8.dp,
                            start = Dimens.horizontalPadding * 1 + 24.dp,
                        ),
                    type = SimpleNote.Type.WARNING,
                    text = stringResource(Res.string.pref_item_persist_vault_key_note),
                )
            }
        },
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
