package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.StateFlow

interface GetAllowTwoPanelLayoutInPortrait : () -> StateFlow<Boolean>
