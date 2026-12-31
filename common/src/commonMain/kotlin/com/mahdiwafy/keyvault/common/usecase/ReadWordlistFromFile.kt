package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface ReadWordlistFromFile : (String) -> IO<List<String>>
