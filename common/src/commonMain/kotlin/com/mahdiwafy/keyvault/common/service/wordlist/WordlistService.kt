package com.mahdiwafy.keyvault.common.service.wordlist

import com.mahdiwafy.keyvault.common.io.IO

interface WordlistService {
    fun get(): IO<List<String>>
}
