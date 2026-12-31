package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DFolderTree2
import com.mahdiwafy.keyvault.common.model.FolderHierarchyMode

interface GetFolderTree {
    fun <T : Any> invoke(
        lens: (T) -> String,
        allFolders: Collection<T>,
        folder: T,
        id: (T) -> String = lens,
        parentId: (T) -> String? = { null },
        hierarchyMode: (T) -> FolderHierarchyMode = { FolderHierarchyMode.Path },
    ): DFolderTree2<T>
}
