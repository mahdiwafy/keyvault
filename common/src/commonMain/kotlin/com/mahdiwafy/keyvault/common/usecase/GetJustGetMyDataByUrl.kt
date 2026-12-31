package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataServiceInfo

interface GetJustGetMyDataByUrl : (String) -> IO<JustGetMyDataServiceInfo?>
