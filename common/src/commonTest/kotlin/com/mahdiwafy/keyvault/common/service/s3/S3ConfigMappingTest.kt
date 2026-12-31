package com.mahdiwafy.keyvault.common.service.s3

import com.mahdiwafy.keyvault.common.model.Password
import com.mahdiwafy.keyvault.common.service.backup.BackupStoreConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class S3ConfigMappingTest {
    private val store = BackupStoreConfig.S3(
        endpoint = "https://minio.lan:9000",
        region = "eu-west-1",
        bucket = "backups",
        prefix = "keyvault",
        accessKeyId = "AKID",
        secretAccessKey = Password("secret"),
        pathStyle = false,
    )

    @Test
    fun `backup store maps to a prefix location and back`() {
        val location = assertNotNull(store.toS3LocationOrNull())

        assertEquals("keyvault/", location.prefix)
        assertEquals("backups", location.bucket.name)
        assertEquals(store.copy(prefix = "keyvault/"), location.toBackupStoreConfig())

        val config = location.toS3ClientConfig()
        assertEquals("https://minio.lan:9000", config.endpoint)
        assertEquals("eu-west-1", config.region)
        assertEquals("backups", config.bucket)
        assertEquals(false, config.pathStyle)
        assertEquals("AKID", config.credentials.accessKeyId)
        assertEquals("secret", config.credentials.secretAccessKey)
    }

    @Test
    fun `incomplete backup store has no location`() {
        assertNull(store.copy(bucket = " ").toS3LocationOrNull())
        assertNull(store.copy(accessKeyId = null).toS3LocationOrNull())
        assertNull(store.copy(secretAccessKey = null).toS3LocationOrNull())
        assertNull(store.copy(prefix = "a/../").toS3LocationOrNull())
    }
}
