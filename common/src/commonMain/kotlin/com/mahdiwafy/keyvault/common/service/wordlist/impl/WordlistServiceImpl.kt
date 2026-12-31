package com.mahdiwafy.keyvault.common.service.wordlist.impl

import arrow.core.partially1
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.handleErrorTap
import com.mahdiwafy.keyvault.common.io.sharedSoftRef
import com.mahdiwafy.keyvault.common.model.FileResource
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.common.service.wordlist.WordlistService
import com.mahdiwafy.keyvault.util.io.useLines
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class WordlistServiceImpl(
    private val textService: TextService,
) : WordlistService {
    companion object {
        private const val TAG = "WordlistService"
    }

    private val wordListIo = ::loadWordlist
        .partially1(textService)
        .handleErrorTap {
            it.printStackTrace()
        }
        .sharedSoftRef(TAG)

    override fun get(): IO<List<String>> = wordListIo
}

private suspend fun loadWordlist(
    textService: TextService,
) = withContext(Dispatchers.IO) {
    textService
        .readFromResources(FileResource.wordlist)
        .useLines { lines ->
            lines
                .filter { line -> line.isNotEmpty() }
                .toList()
        }
}
