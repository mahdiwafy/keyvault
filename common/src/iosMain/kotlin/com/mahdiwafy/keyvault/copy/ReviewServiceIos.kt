package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.service.review.ReviewService
import com.mahdiwafy.keyvault.platform.LeContext

object ReviewServiceIos : ReviewService {
    override fun request(context: LeContext): IO<Unit> = ioUnit()
}
