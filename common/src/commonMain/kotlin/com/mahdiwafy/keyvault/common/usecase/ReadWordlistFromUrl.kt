package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface ReadWordlistFromUrl : (String) -> IO<List<String>>
