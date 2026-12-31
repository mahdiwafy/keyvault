package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DTag
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetTags
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetTagsImpl(
    private val getCiphers: GetCiphers,
) : GetTags {
    companion object {
        private const val TAG = "GetTags"
    }

    override fun invoke(): Flow<List<DTag>> = getCiphers()
        .map { ciphers ->
            ciphers
                .asSequence()
                .flatMap {
                    it.tags
                }
                .map { tag ->
                    DTag(
                        name = tag,
                    )
                }
                .distinct()
                .toList()
        }
}
