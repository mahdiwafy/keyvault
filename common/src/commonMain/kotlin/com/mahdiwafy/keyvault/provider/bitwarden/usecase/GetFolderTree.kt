package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DFolderTree2
import com.mahdiwafy.keyvault.common.model.FolderHierarchyMode
import com.mahdiwafy.keyvault.common.usecase.GetFolderTree
import com.mahdiwafy.keyvault.common.util.createFolderHierarchy

/**
 * @author Wafy
 */
class GetFolderTreeImpl : GetFolderTree {
    companion object {
        private const val TAG = "GetFolderTree.bitwarden"
    }

    override fun <T : Any> invoke(
        lens: (T) -> String,
        allFolders: Collection<T>,
        folder: T,
        id: (T) -> String,
        parentId: (T) -> String?,
        hierarchyMode: (T) -> FolderHierarchyMode,
    ): DFolderTree2<T> {
        val hierarchy = createFolderHierarchy(
            lens = lens,
            allFolders = allFolders,
            folder = folder,
            id = id,
            parentId = parentId,
            hierarchyMode = hierarchyMode,
        )
        return DFolderTree2(
            folder = hierarchy.folder,
            hierarchy = hierarchy.nodes
                .map { node ->
                    DFolderTree2.Node(
                        name = node.name,
                        folder = node.folder,
                    )
                },
        )
    }
}
