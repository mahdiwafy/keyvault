package com.mahdiwafy.keyvault.common.service.review

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.platform.LeContext

interface ReviewService {
    fun request(
        context: LeContext,
    ): IO<Unit>
}
