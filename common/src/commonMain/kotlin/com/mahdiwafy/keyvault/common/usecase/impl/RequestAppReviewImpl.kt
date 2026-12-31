package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.flatTap
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.logging.postDebug
import com.mahdiwafy.keyvault.common.service.review.ReviewLog
import com.mahdiwafy.keyvault.common.service.review.ReviewService
import com.mahdiwafy.keyvault.common.usecase.RequestAppReview
import com.mahdiwafy.keyvault.feature.crashlytics.crashlyticsTap
import com.mahdiwafy.keyvault.platform.LeContext
import kotlin.time.Clock
import kotlin.time.Duration

class RequestAppReviewImpl(
    private val logRepository: LogRepository,
    private val reviewLog: ReviewLog,
    private val reviewService: ReviewService,
) : RequestAppReview {
    companion object {
        private const val TAG = "RequestAppReview"

        /**
         * After this period, the app will try
         * to request a user to review the app.
         */
        private val PERIOD = with(Duration) { 28.days }
    }

    override fun invoke(
        context: LeContext,
    ): IO<Unit> = reviewLog
        .getLastRequestedAt()
        .toIO()
        .flatMap { lastRequestedAt ->
            val canRequest = kotlin.run {
                lastRequestedAt
                    ?: return@run true
                val age = Clock.System.now() - lastRequestedAt
                age > PERIOD
            }
            if (canRequest) {
                reviewService
                    .request(context)
                    .flatTap {
                        val now = Clock.System.now()
                        reviewLog.setLastRequestedAt(now)
                    }
                    .effectTap {
                        logRepository.postDebug(TAG) {
                            "Sent app review request."
                        }
                    }
            } else {
                ioUnit()
                    .effectTap {
                        logRepository.postDebug(TAG) {
                            "Ignored app review request: " +
                                    "too little time has passed since the last request."
                        }
                    }
            }
        }
        .crashlyticsTap()
}
