package com.mahdiwafy.keyvault.feature.home.settings.uiscale

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.UI_SCALE_MAX
import com.mahdiwafy.keyvault.common.model.UI_SCALE_MAX_STEP
import com.mahdiwafy.keyvault.common.model.UI_SCALE_MIN
import com.mahdiwafy.keyvault.common.model.uiScaleFromStep
import com.mahdiwafy.keyvault.common.model.uiScaleToStep
import com.mahdiwafy.keyvault.common.usecase.GetUiScale
import com.mahdiwafy.keyvault.common.usecase.PutUiScale
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

@Composable
fun produceUiScaleState(): Loadable<UiScaleState> =
    with(currentKoinScope()) {
        val getUiScale = get<GetUiScale>()
        val putUiScale = get<PutUiScale>()
        produceScreenState(
            key = "ui_scale",
            initial = Loadable.Loading,
            args = arrayOf(getUiScale, putUiScale),
        ) {
            uiScaleStateProducer(getUiScale, putUiScale)
                .map { Loadable.Ok(it) }
        }
    }

suspend fun RememberStateFlowScope.uiScaleStateProducer(
    getUiScale: GetUiScale,
    putUiScale: PutUiScale,
): Flow<UiScaleState> {
    // Matches the clamping of the desktop window density.
    val appliedScaleFlow = getUiScale()
        .map { it.coerceIn(UI_SCALE_MIN, UI_SCALE_MAX) }
    val initialStep = uiScaleToStep(appliedScaleFlow.first())
    val stepSink = mutablePersistedFlow("step") { initialStep }

    fun onStepChange(step: Int) {
        stepSink.value = step.coerceIn(0, UI_SCALE_MAX_STEP)
    }

    fun onSave() {
        putUiScale(uiScaleFromStep(stepSink.value))
            .launchIn(appScope)
        navigate(NavigationIntent.Pop)
    }

    fun onDismiss() {
        navigate(NavigationIntent.Pop)
    }

    return combine(
        stepSink,
        appliedScaleFlow,
    ) { step, appliedScale ->
        UiScaleState(
            step = step,
            appliedScale = appliedScale,
            canSave = step != uiScaleToStep(appliedScale),
            onStepChange = ::onStepChange,
            onSave = ::onSave,
            onDismiss = ::onDismiss,
        )
    }
}
