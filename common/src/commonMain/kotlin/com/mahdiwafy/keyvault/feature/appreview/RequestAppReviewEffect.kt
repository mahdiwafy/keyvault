package com.mahdiwafy.keyvault.feature.appreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetShouldRequestAppReview
import com.mahdiwafy.keyvault.common.usecase.RequestAppReview
import com.mahdiwafy.keyvault.platform.LocalLeContext
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject

@Composable
fun RequestAppReviewEffect() {
    val getShouldRequestAppReview: GetShouldRequestAppReview = koinInject()
    val requestAppReview: RequestAppReview = koinInject()

    val context by rememberUpdatedState(LocalLeContext)
    LaunchedEffect(Unit) {
        val shouldAskForReview = getShouldRequestAppReview()
            .first()
        if (shouldAskForReview) {
            requestAppReview(context)
                .attempt()
                .launchIn(GlobalScope)
        }
    }
}
