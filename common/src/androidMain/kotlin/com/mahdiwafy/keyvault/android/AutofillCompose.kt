package com.mahdiwafy.keyvault.android

import androidx.compose.foundation.Image
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.AppMode
import com.mahdiwafy.keyvault.LocalAppMode
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.LinkInfoAndroid
import com.mahdiwafy.keyvault.common.model.LinkInfoPlatform
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.extract.LinkInfoExtractor
import com.mahdiwafy.keyvault.copy.AndroidLinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.feature.favicon.FaviconUrl
import com.mahdiwafy.keyvault.feature.keyvault.AppRoute
import com.mahdiwafy.keyvault.feature.keyvault.AuthScreen
import com.mahdiwafy.keyvault.feature.keyvault.LocalAuthScreen
import com.mahdiwafy.keyvault.feature.navigation.NavigationNode
import com.mahdiwafy.keyvault.pick
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.cancel
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmptyForRow
import com.mahdiwafy.keyvault.ui.KeyVaultLoadingIndicator
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.composable
import com.mahdiwafy.keyvault.ui.icons.FaviconIcon
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun AutofillScaffold(
    topBar: @Composable () -> Unit,
) {
    ExtensionScaffold(
        header = {
            topBar()
        },
    ) {
        NavigationNode(
            id = "App:Autofill",
            route = AppRoute,
        )
    }
}

/**
 * The header of the autofill picker: the app or the website to fill,
 * and a button that cancels the pick.
 */
@Composable
fun AutofillPickTopBar() {
    Column {
        Row(
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                    horizontal = Dimens.horizontalPadding,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f),
            ) {
                val args = AppMode.pick.getOrNull(LocalAppMode.current)?.args
                AppInfo(
                    packageName = args?.applicationId,
                    webDomain = args?.webDomain,
                    webScheme = args?.webScheme,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            val context by rememberUpdatedState(newValue = LocalContext.current)
            TextButton(
                onClick = {
                    context.closestActivityOrNull?.finish()
                },
            ) {
                Icon(Icons.Outlined.Close, null)
                Spacer(
                    modifier = Modifier
                        .width(Dimens.buttonIconPadding),
                )
                Text(
                    text = stringResource(Res.string.cancel),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun PasskeyScaffold(
    topBar: @Composable () -> Unit,
) {
    ExtensionScaffold(
        header = {
            topBar()
        },
    ) {
        NavigationNode(
            id = "App:Passkey",
            route = AppRoute,
        )
    }
}

@Composable
fun ExtensionScaffold(
    header: @Composable BoxScope.() -> Unit,
    compact: Boolean = false,
    onScrimClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    // Floating card over the requesting app, in the style of the
    // Android permission / Credential Manager prompt (user decision
    // 2027-01-02): translucent activity, dimmed scrim, card with
    // margins on every side and fully rounded corners, sliding up
    // with a spring. Compact surfaces (unlock, user verification,
    // loading, error) only take the lower part of the screen so the
    // requesting app stays visible; picker/save surfaces are tall
    // cards with internal scrolling.
    val heightFraction by animateFloatAsState(
        targetValue = if (compact) 0.58f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "extensionCardHeight",
    )
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val entryProgress by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "extensionCardEntry",
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .then(
                if (onScrimClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onScrimClick,
                    )
                } else {
                    Modifier
                },
            ),
    ) {
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 14.dp, vertical = 16.dp)
            .fillMaxWidth()
            .fillMaxHeight(heightFraction)
            .graphicsLayer {
                translationY = (1f - entryProgress) * 96.dp.toPx()
                alpha = entryProgress
            }
            // The card itself must not fall through to the scrim click.
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        val horizontalInsets = WindowInsets.statusBars
            .union(WindowInsets.navigationBars)
            .union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal)
        Box(
            modifier = Modifier
                .windowInsetsPadding(horizontalInsets),
        ) {
            header()
        }

        Box(
            modifier = Modifier
                .clip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize(),
        ) {
            CompositionLocalProvider(
                LocalAuthScreen provides AuthScreen(
                    reason = null,
                    style = AuthScreen.Style.DIALOG,
                ),
            ) {
                content()
            }
        }
    }
    }
}

@Composable
fun AppInfo(
    packageName: String?,
    webDomain: String?,
    webScheme: String?,
) {
    when {
        webDomain != null && webScheme != null -> {
            AppInfoWeb(
                webDomain = webDomain,
                webScheme = webScheme,
            )
        }

        packageName != null -> {
            AppInfoAndroid(
                packageName = packageName,
            )
        }

        else -> {
            Text(
                text = "Autofill with KeyVault",
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AppInfoWeb(
    webDomain: String,
    webScheme: String,
) {
    var state by remember(webDomain) {
        mutableStateOf<Loadable<AppInfoData>>(Loadable.Loading)
    }

    LaunchedEffect(webDomain) {
        val data = AppInfoData(
            label = webDomain,
            icon = {
                FaviconIcon(
                    modifier = Modifier
                        .clip(CircleShape),
                    imageModel = {
                        FaviconUrl(
                            url = "$webScheme://$webDomain",
                        )
                    },
                )
            },
        )
        state = Loadable.Ok(data)
    }

    AppInfo(
        state = state,
    )
}

@Composable
private fun AppInfoAndroid(
    packageName: String,
) {
    val linkInfoExtractors = koinInject<AndroidLinkInfoExtractorRegistry>().values

    var state by remember(packageName) {
        mutableStateOf<Loadable<AppInfoData>>(Loadable.Loading)
    }

    LaunchedEffect(packageName) {
        val linkInfo = LinkInfoPlatform.Android(packageName)
        val linkInfoData = linkInfoExtractors
            .filter { it.from == LinkInfoPlatform.Android::class && it.handles(linkInfo) }
            .firstNotNullOfOrNull { extractor ->
                val model = extractor
                    .extractInfo(linkInfo)
                    .attempt()
                    .bind()
                    .getOrNull()
                when (model) {
                    is LinkInfoAndroid.Installed ->
                        AppInfoData(
                            label = model.label,
                            icon = {
                                Image(
                                    modifier = Modifier
                                        .clip(CircleShape),
                                    painter = model.icon,
                                    contentDescription = null,
                                )
                            },
                        )

                    else -> null
                }
            }
            ?: AppInfoData(label = packageName)
        state = Loadable.Ok(linkInfoData)
    }

    AppInfo(
        state = state,
    )
}

@Composable
private fun AppInfo(
    state: Loadable<AppInfoData>,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon = remember(state) {
            when (state) {
                is Loadable.Loading ->
                    composable {
                        KeyVaultLoadingIndicator()
                    }

                is Loadable.Ok -> if (state.value.icon != null) {
                    composable {
                        state.value.icon.invoke()
                    }
                } else {
                    // do not show an icon
                    null
                }
            }
        }
        ExpandedIfNotEmptyForRow(valueOrNull = icon) { content ->
            Row {
                Box(
                    modifier = Modifier
                        .size(24.dp),
                ) {
                    content()
                }
                Spacer(
                    modifier = Modifier
                        .width(16.dp),
                )
            }
        }
        Column {
            Text(
                text = "Autofill for",
                style = MaterialTheme.typography.labelSmall,
                color = LocalContentColor.current
                    .combineAlpha(MediumEmphasisAlpha),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
            if (state is Loadable.Ok) {
                Text(
                    text = state.value.label,
                    style = MaterialTheme.typography.titleMedium,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
    }
}

private class AppInfoData(
    val label: String,
    val icon: (@Composable () -> Unit)? = null,
)
