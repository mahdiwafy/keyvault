package com.mahdiwafy.keyvault.common.model

interface GroupableShapeItem<T> {
    fun withShape(shape: Int): T
}
