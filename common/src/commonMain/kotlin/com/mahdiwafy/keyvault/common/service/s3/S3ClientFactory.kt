package com.mahdiwafy.keyvault.common.service.s3

import com.mahdiwafy.keyvault.common.service.http.StorageHttpClient
import com.mahdiwafy.keyvault.util.s3.KtorS3Client
import com.mahdiwafy.keyvault.util.s3.S3Client
import com.mahdiwafy.keyvault.util.s3.S3ClientConfig

fun interface S3ClientFactory {
    suspend fun create(
        config: S3ClientConfig,
    ): S3Client
}

class KtorS3ClientFactory(
    private val httpClient: StorageHttpClient,
) : S3ClientFactory {
    override suspend fun create(
        config: S3ClientConfig,
    ): S3Client = KtorS3Client(
        httpClient = httpClient.client,
        config = config,
    )
}
