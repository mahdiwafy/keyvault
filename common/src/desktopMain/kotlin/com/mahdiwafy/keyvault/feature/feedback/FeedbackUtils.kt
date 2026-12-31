package com.mahdiwafy.keyvault.feature.feedback

import com.mahdiwafy.keyvault.build.BuildKonfig

actual fun getFeedbackSubject(): String = run {
    val date = BuildKonfig.buildDate
    "Feedback Desktop/$date"
}
