package com.mahdiwafy.keyvault.provider.bitwarden.upload

import android.content.Context
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirectory
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent
import com.mahdiwafy.keyvault.util.io.atomic.AtomicRelativePath
import com.mahdiwafy.keyvault.util.io.toLocalPath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PendingUploadDirProviderAndroid(
    private val context: Context,
) : PendingUploadDirProvider {

    override suspend fun get(
        scope: PendingUploadScope,
    ) = withContext(Dispatchers.IO) {
        PendingUploadDirectory(
            root = context.filesDir.toLocalPath(),
            relativePath = AtomicRelativePath.fromComponents(
                AtomicPathComponent.parse(scope.namespace),
                AtomicPathComponent.parse(scope.accountId),
            ),
        )
    }
}
