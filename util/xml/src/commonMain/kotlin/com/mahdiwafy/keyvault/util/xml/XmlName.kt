package com.mahdiwafy.keyvault.util.xml

/** An element name resolved against its in-scope namespace declarations. */
data class XmlName(
    val namespace: String?,
    val local: String,
)
