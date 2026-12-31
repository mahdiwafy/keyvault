package com.mahdiwafy.keyvault.feature.justgetdata.directory

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataServiceInfo
import com.mahdiwafy.keyvault.feature.dialog.Dialog
import com.mahdiwafy.keyvault.feature.home.vault.component.ItemGroup
import com.mahdiwafy.keyvault.feature.justdeleteme.directory.FlatSendEmailItem
import com.mahdiwafy.keyvault.feature.justgetdata.AhDifficulty
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryViewState
import com.mahdiwafy.keyvault.feature.tfa.directory.FlatLaunchBrowserItem
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.ProvideScaffoldLocalValues
import com.mahdiwafy.keyvault.ui.ScaffoldColumn
import com.mahdiwafy.keyvault.ui.icons.KeyVaultTwoFa
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.markdown.MarkdownText
import com.mahdiwafy.keyvault.ui.poweredby.PoweredByJustGetMyData
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonText
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
fun JustGetMyDataViewDialogScreen(
    args: JustGetMyDataViewDialogRoute.Args,
) {
    val loadableState = produceJustGetMyDataViewState(
        args = args,
    )
    JustGetMyDataViewDialogScreen(
        args = args,
        loadableState = loadableState,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JustGetMyDataViewDialogScreen(
    args: JustGetMyDataViewDialogRoute.Args,
    loadableState: Loadable<ServiceDirectoryViewState<JustGetMyDataServiceInfo>>,
) {
    Dialog(
        icon = icon(Icons.Outlined.KeyVaultTwoFa),
        title = {
            when (loadableState) {
                is Loadable.Loading -> {
                    SkeletonText(
                        modifier = Modifier
                            .width(72.dp),
                    )
                }

                is Loadable.Ok -> {
                    Text(
                        text = loadableState.value.model.name,
                    )
                }
            }
            Text(
                text = stringResource(Res.string.justgetmydata_title),
                style = MaterialTheme.typography.titleSmall,
                color = LocalContentColor.current
                    .combineAlpha(MediumEmphasisAlpha),
            )
            AhDifficulty(
                modifier = Modifier
                    .padding(top = 4.dp),
                model = args.model,
            )
        },
        content = {
            // The rows of a dialog are not cards.
            ProvideScaffoldLocalValues(expressive = false) {
                Column {
                    Content(
                        args = args,
                    )
                }
            }
        },
        contentScrollable = true,
        actions = {
            val updatedOnClose by rememberUpdatedState(loadableState.getOrNull()?.onClose)
            TextButton(
                enabled = updatedOnClose != null,
                onClick = {
                    updatedOnClose?.invoke()
                },
            ) {
                Text(stringResource(Res.string.close))
            }
        },
    )
}

@Composable
fun JustGetMyDataViewFullScreen(
    args: JustGetMyDataViewDialogRoute.Args,
) {
    val loadableState = produceJustGetMyDataViewState(
        args = args,
    )
    JustGetMyDataViewFullScreen(
        args = args,
        loadableState = loadableState,
    )
}

@Composable
fun JustGetMyDataViewFullScreen(
    args: JustGetMyDataViewDialogRoute.Args,
    loadableState: Loadable<ServiceDirectoryViewState<JustGetMyDataServiceInfo>>,
) {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    when (loadableState) {
                        is Loadable.Loading -> {
                            SkeletonText(
                                modifier = Modifier
                                    .width(72.dp),
                            )
                        }

                        is Loadable.Ok -> {
                            Text(
                                text = loadableState.value.model.name,
                            )
                        }
                    }
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        AhDifficulty(
            modifier = Modifier
                .padding(horizontal = Dimens.textHorizontalPadding),
            model = args.model,
        )
        Spacer(
            modifier = Modifier
                .height(8.dp),
        )
        Content(
            args = args,
        )
    }
}

@Composable
fun ColumnScope.Content(
    args: JustGetMyDataViewDialogRoute.Args,
) {
    val notes = args.model.notes
    if (notes != null) {
        MarkdownText(
            modifier = Modifier
                .padding(horizontal = Dimens.textHorizontalPadding),
            markdown = notes,
        )
        Spacer(
            modifier = Modifier
                .height(16.dp),
        )
    }

    val email = args.model.email
    val websiteUrl = args.model.url
    ItemGroup {
        if (email != null) {
            item("email") {
                FlatSendEmailItem(
                    email = email,
                    subject = args.model.emailSubject,
                    body = args.model.emailBody,
                )
            }
        }
        if (websiteUrl != null) {
            item("website") {
                FlatLaunchBrowserItem(
                    title = stringResource(Res.string.uri_action_launch_website_title),
                    url = websiteUrl,
                )
            }
        }
    }

    Spacer(
        modifier = Modifier
            .height(8.dp),
    )

    PoweredByJustGetMyData(
        modifier = Modifier
            .padding(horizontal = Dimens.textHorizontalPadding)
            .fillMaxWidth(),
    )
}
