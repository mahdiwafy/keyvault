package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.MasterSession

/**
 * Publishing takes ownership of a key session: an unpublished candidate is closed on failure,
 * while a published session is owned by the repository even if the caller is then cancelled.
 */
interface PutVaultSession : (MasterSession) -> IO<Unit>
