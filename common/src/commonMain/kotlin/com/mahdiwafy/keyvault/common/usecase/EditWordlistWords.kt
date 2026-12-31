package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.EditWordlistWordsRequest

/**
 * Adds, removes or replaces the words of a wordlist. Fails with
 * [com.mahdiwafy.keyvault.common.exception.WordlistWordException]
 * if the change is refused.
 */
interface EditWordlistWords : (EditWordlistWordsRequest) -> IO<Unit>
