package com.mahdiwafy.keyvault.platform

expect abstract class LeUri

expect fun leParseUri(uri: String): LeUri
