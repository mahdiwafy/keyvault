package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.justdeleteme.JustDeleteMeServiceInfo

interface GetJustDeleteMeByUrl : (String) -> IO<JustDeleteMeServiceInfo?>
