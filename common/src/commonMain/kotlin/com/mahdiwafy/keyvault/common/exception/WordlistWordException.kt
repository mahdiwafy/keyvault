package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.common.model.WordlistWordError

/**
 * Thrown when a change to the words of a wordlist is refused.
 */
class WordlistWordException(
    val error: WordlistWordError,
) : IllegalArgumentException("Invalid wordlist words: $error"), NoAnalytics
