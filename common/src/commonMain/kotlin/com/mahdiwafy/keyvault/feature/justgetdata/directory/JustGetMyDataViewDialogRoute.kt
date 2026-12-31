package com.mahdiwafy.keyvault.feature.justgetdata.directory

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.Dataset
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataServiceInfo
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.iconSmall

data class JustGetMyDataViewDialogRoute(
    val args: Args,
) : DialogRoute {
    companion object {
        fun actionOrNull(
            translator: TranslatorScope,
            justGetMyData: JustGetMyDataServiceInfo,
            navigate: (NavigationIntent) -> Unit,
        ) = action(
            translator = translator,
            justGetMyData = justGetMyData,
            navigate = navigate,
        )

        fun action(
            translator: TranslatorScope,
            justGetMyData: JustGetMyDataServiceInfo,
            navigate: (NavigationIntent) -> Unit,
        ) = FlatItemAction(
            id = "justGetMyData.service.view",
            leading = iconSmall(Icons.Outlined.AccountBox, Icons.Outlined.Dataset),
            title = Res.string.uri_action_get_my_data_account_title.wrap(),
            onClick = {
                val route = JustGetMyDataViewDialogRoute(
                    args = Args(
                        model = justGetMyData,
                    ),
                )
                val intent = NavigationIntent.NavigateToRoute(route)
                navigate(intent)
            },
        )
    }

    data class Args(
        val model: JustGetMyDataServiceInfo,
    )

    @Composable
    override fun Content() {
        JustGetMyDataViewDialogScreen(
            args = args,
        )
    }
}
