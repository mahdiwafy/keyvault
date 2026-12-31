package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics

class PremiumException : RuntimeException("The call requires Premium subscription."), NoAnalytics
