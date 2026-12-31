package com.mahdiwafy.keyvault.common.exception.watchtower

import com.mahdiwafy.keyvault.common.model.NoAnalytics

class PasswordPwnedDisabledException : RuntimeException(), NoAnalytics
