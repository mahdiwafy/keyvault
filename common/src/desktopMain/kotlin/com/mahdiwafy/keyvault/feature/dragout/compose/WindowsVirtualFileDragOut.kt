package com.mahdiwafy.keyvault.feature.dragout.compose

import com.mahdiwafy.keyvault.desktop.NativeDragSession
import com.mahdiwafy.keyvault.desktop.WindowsVirtualFileCallbacks
import com.mahdiwafy.keyvault.desktop.WindowsVirtualFileEntry
import com.mahdiwafy.keyvault.desktop.WindowsVirtualFileReader
import com.mahdiwafy.keyvault.desktop.startWindowsVirtualFiles
import com.mahdiwafy.keyvault.common.service.dragout.PreparedContent

/** OLE recipients read each virtual file through positional streams, possibly after the drag loop returns. */
internal class WindowsVirtualFileDragOut(
    contents: List<PreparedContent>,
    private val startVirtualFiles:
        (List<WindowsVirtualFileEntry>, WindowsVirtualFileCallbacks) -> NativeDragSession? =
        ::startWindowsVirtualFiles,
) : NativeDragOffer(NativeDragFiles.Prepared(contents)), WindowsVirtualFileCallbacks {
    override fun startNative(): NativeDragSession? {
        val files = contents.mapIndexed { index, content -> WindowsVirtualFileEntry(names[index], content.size) }
        return startVirtualFiles(files, this)
    }

    override fun openReader(index: Int): WindowsVirtualFileReader {
        val reader = offered(index).openReader()
        return object : WindowsVirtualFileReader {
            override fun readAt(offset: Long, data: ByteArray, length: Int): Int =
                reader.readAt(offset, data, 0, length)

            override fun close() = reader.close()
        }
    }
}
