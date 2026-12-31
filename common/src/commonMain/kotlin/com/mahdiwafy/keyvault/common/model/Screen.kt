package com.mahdiwafy.keyvault.common.model

/**
 * @author Wafy
 */
sealed class Screen {
    data object On : Screen()
    data object Off : Screen()
}
