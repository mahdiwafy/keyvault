package com.mahdiwafy.keyvault.wear.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.LocalContentColor
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.common.usecase.ClearData
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptEffect
import com.mahdiwafy.keyvault.feature.changepassword.ChangePasswordState
import com.mahdiwafy.keyvault.feature.keyvault.LocalAuthScreen
import com.mahdiwafy.keyvault.feature.keyvault.setup.setupScreenState
import com.mahdiwafy.keyvault.feature.keyvault.unlock.UnlockScreenTheVaultIsLockedTitle
import com.mahdiwafy.keyvault.feature.keyvault.unlock.UnlockState
import com.mahdiwafy.keyvault.feature.keyvault.unlock.unlockScreenState
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.TextHolder.Value
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.yubikey.YubiKeyPromptEffect
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.setup_button_create_vault
import com.mahdiwafy.keyvault.res.unlock_button_unlock
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.PasswordFlatTextField
import com.mahdiwafy.keyvault.ui.focus.focusRequester2
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.wear.ui.DefaultEdgeButton
import com.mahdiwafy.keyvault.wear.ui.ProxyMaterial3Styles
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldLoader
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldScreen
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearLoadingScreen() {
    WearScaffoldScreen(
        title = null,
        overlay = {
            WearScaffoldLoader(
                modifier = Modifier,
                visible = true,
            )
        },
    ) {
        // Do nothing
    }
}
