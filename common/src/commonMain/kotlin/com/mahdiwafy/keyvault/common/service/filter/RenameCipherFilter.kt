package com.mahdiwafy.keyvault.common.service.filter

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.filter.model.RenameCipherFilterRequest

interface RenameCipherFilter : (RenameCipherFilterRequest) -> IO<Unit>
