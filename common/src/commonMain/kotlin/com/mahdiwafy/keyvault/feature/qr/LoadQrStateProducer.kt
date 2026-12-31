package com.mahdiwafy.keyvault.feature.qr

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable

@Composable
expect fun produceLoadQrState(): Loadable<LoadQrState>
