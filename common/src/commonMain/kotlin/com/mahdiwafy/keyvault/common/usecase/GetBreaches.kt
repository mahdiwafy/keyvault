package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachGroup

interface GetBreaches : (Boolean) -> IO<HibpBreachGroup>
