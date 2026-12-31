package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork

/**
 * Changes how this device reaches its linked apps. While linked, the live sync session
 * restarts with the new settings.
 */
interface PutAppLinkNetwork : (P2pNetwork) -> IO<Unit>
