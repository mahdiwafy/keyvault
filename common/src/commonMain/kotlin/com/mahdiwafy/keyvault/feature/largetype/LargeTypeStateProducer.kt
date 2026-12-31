package com.mahdiwafy.keyvault.feature.largetype

import androidx.compose.runtime.Composable
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.common.util.asCodePointsSequence
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Composable
fun produceLargeTypeScreenState(
    args: LargeTypeRoute.Args,
): Loadable<LargeTypeState> = produceScreenState(
    key = "largetype",
    args = arrayOf(
        args,
    ),
    initial = Loadable.Loading,
) {
    largeTypeStateProducer(args)
}

suspend fun RememberStateFlowScope.largeTypeStateProducer(
    args: LargeTypeRoute.Args,
): Flow<Loadable<LargeTypeState>> {
    val selectedPositionSink = mutablePersistedFlow("index") {
        -1
    }

    fun onClose() {
        navigatePopSelf()
    }

    fun onClickCodePoint(index: Int) {
        selectedPositionSink.value = index
    }

    val hasUnicodeSurrogates = args.phrases
        .any { phrase ->
            phrase.any { it.isSurrogate() }
        }
    val text = if (hasUnicodeSurrogates) {
        translate(Res.string.largetype_unicode_surrogate_note)
    } else {
        null
    }

    val groups = args.phrases
        .mapIndexed { phraseIndex, phrase ->
            val offset = args.phrases
                .take(phraseIndex)
                .sumOf { it.length }
            phrase
                .asCodePointsSequence()
                .mapIndexed { index, codePoint ->
                    val finalIndex = offset + index
                    LargeTypeState.Item(
                        text = codePoint,
                        index = finalIndex,
                        colorize = args.colorize,
                        onClick = ::onClickCodePoint
                            .partially1(finalIndex),
                    )
                }
                .toList()
        }
    return selectedPositionSink
        .map { index ->
            val state = LargeTypeState(
                text = text,
                index = index,
                groups = groups,
                onClose = ::onClose,
            )
            Loadable.Ok(state)
        }
}
