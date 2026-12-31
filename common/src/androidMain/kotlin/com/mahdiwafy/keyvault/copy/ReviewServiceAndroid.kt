package com.mahdiwafy.keyvault.copy

import android.app.Application
import android.content.Context
import com.mahdiwafy.keyvault.android.closestActivityOrNull
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.review.ReviewService
import com.mahdiwafy.keyvault.platform.LeContext
import com.google.android.gms.tasks.Task
import com.google.android.play.core.review.ReviewManagerFactory
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.Dispatchers

class ReviewServiceAndroid(
    private val context: Context,
) : ReviewService {
    private val reviewManager = ReviewManagerFactory.create(context.applicationContext)

    override fun request(
        context: LeContext,
    ): IO<Unit> = ioEffect(Dispatchers.Main) {
        val activity = context.context.closestActivityOrNull
        requireNotNull(activity) {
            "Failed to find activity for App review."
        }

        val reviewInfo = reviewManager
            .requestReviewFlow()
            .await()
        reviewManager
            .launchReviewFlow(activity, reviewInfo)
            .await()
    }
}

private suspend fun <T> Task<T>.await() = suspendCoroutine<T> { continuation ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) {
            continuation.resume(task.result as T)
        } else {
            continuation.resumeWithException(task.exception!!)
        }
    }
}
