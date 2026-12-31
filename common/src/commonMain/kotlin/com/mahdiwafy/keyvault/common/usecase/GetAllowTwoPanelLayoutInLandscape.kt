package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.StateFlow

interface GetAllowTwoPanelLayoutInLandscape : () -> StateFlow<Boolean>
