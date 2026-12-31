package com.mahdiwafy.keyvault.feature.auth.bitwarden

import com.mahdiwafy.keyvault.feature.editor.RowDescriptor
import java.io.Serializable

/** Binary name and UID of rows stored in Android screen bundles before the shared editor. */
@Suppress("unused")
private class Foo2Persistable(
    private val key: String,
    private val type: String,
) : Serializable {
    private fun readResolve(): Any = RowDescriptor(key, type)

    private companion object {
        private const val serialVersionUID = 6225210388711638538L
    }
}
