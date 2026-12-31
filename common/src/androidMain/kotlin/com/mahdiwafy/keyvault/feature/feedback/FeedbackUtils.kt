package com.mahdiwafy.keyvault.feature.feedback

import android.os.Build
import com.mahdiwafy.keyvault.build.BuildKonfig

actual fun getFeedbackSubject(): String = kotlin.run {
    val date = BuildKonfig.buildDate
    val sdk = Build.VERSION.SDK_INT
    "Feedback Android/$date/$sdk"
}
