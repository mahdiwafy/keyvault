package com.mahdiwafy.keyvault.android

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.core.os.BundleCompat
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.largetype.LargeTypeContent
import com.mahdiwafy.keyvault.feature.largetype.produceLargeTypeScreenState
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.NavigationNode
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.platform.recordLog
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.KeepScreenOnEffect
import com.mahdiwafy.keyvault.ui.ScaffoldColumn
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource
import kotlinx.parcelize.Parcelize

/**
 * A screen that does show the provided text in a Large type
 * style, even if the vault is locked.
 */
class LargeTypeActivity : BaseActivity() {
    companion object {
        private const val KEY_ARGUMENTS = "arguments"

        fun getIntent(
            context: Context,
            args: Args,
        ): Intent = Intent(context, LargeTypeActivity::class.java).apply {
            putExtra(KEY_ARGUMENTS, args)
        }
    }

    @Parcelize
    data class Args(
        val phrases: List<String>,
        val colorize: Boolean,
    ) : Parcelable

    private val argsOrNull by lazy {
        val extras = intent.extras
            ?: return@lazy null
        val model = BundleCompat
            .getParcelable(extras, KEY_ARGUMENTS, Args::class.java)
        model
    }

    private val args
        get() = requireNotNull(argsOrNull) {
            "Large type Activity must be called with arguments provided!"
        }

    private val route by lazy {
        LargeTypeRoute(
            phrases = args.phrases,
            colorize = args.colorize,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recordLog("Opened large type activity")
    }

    @Composable
    override fun Content() {
        if (argsOrNull == null) {
            val text = "Activity requires arguments to display, none " +
                    "were granted!"
            Text(
                modifier = Modifier
                    .padding(16.dp),
                text = text,
                color = MaterialTheme.colorScheme.error,
            )
            return
        }

        NavigationNode(
            id = "LargeType:Main",
            route = route,
        )
    }
}

private class LargeTypeRoute(
    val phrases: List<String>,
    val colorize: Boolean,
) : Route {
    @Composable
    override fun Content() {
        LargeTypeScreen(
            phrases = phrases,
            colorize = colorize,
        )
    }
}

@Composable
private fun LargeTypeScreen(
    phrases: List<String>,
    colorize: Boolean,
) {
    val loadableState = produceLargeTypeScreenState(
        com.mahdiwafy.keyvault.feature.largetype.LargeTypeRoute.Args(
            phrases = phrases,
            colorize = colorize,
        ),
    )

    KeepScreenOnEffect()

    val navigationController by rememberUpdatedState(LocalNavigationController.current)
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(stringResource(Res.string.largetype_title))
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            val intent = NavigationIntent.Pop
                            navigationController.queue(intent)
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = null,
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        val state = loadableState.getOrNull()
        if (state != null) {
            LargeTypeContent(
                state = state,
            )
        }
    }
}
