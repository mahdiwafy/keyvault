package com.mahdiwafy.keyvault.common.util

operator fun Int.contains(other: Int) = (other and this) == other
