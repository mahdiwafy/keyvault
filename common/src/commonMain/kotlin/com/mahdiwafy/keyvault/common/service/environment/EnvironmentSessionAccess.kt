package com.mahdiwafy.keyvault.common.service.environment

import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.usecase.AddCipher
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.TrashCipherById
import kotlinx.coroutines.CoroutineScope

fun interface EnvironmentSessionAccess {
    operator fun invoke(session: MasterSession.Key): EnvironmentSessionDependencies?
}

class EnvironmentSessionDependencies(
    val getCiphers: GetCiphers,
    val getProfiles: GetProfiles,
    val getCollections: GetCollections,
    val addCipher: AddCipher,
    val trashCipher: TrashCipherById,
    val scope: CoroutineScope,
)
