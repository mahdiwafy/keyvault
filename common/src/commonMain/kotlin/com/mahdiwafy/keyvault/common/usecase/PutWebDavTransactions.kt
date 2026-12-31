package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface PutWebDavTransactions : (Boolean) -> IO<Unit>
