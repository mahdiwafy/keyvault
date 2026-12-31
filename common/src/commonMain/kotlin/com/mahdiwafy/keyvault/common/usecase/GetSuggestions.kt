package com.mahdiwafy.keyvault.common.usecase

import arrow.optics.Getter
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AutofillTarget
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory

interface GetSuggestions<T> : (
    List<T>,
    Getter<T, DSecret>,
    AutofillTarget,
    EquivalentDomainsBuilderFactory,
) -> IO<List<T>>
