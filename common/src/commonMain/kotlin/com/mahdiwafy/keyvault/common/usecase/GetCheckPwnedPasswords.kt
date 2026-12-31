package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow

interface GetCheckPwnedPasswords : () -> Flow<Boolean>
