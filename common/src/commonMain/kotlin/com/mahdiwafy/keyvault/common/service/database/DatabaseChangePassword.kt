package com.mahdiwafy.keyvault.common.service.database

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.MasterKey

interface DatabaseChangePassword {
    /**
     * Changes the password of the database. After executing the function, you should create a
     * new database manager with a new master key.
     */
    fun changePassword(newMasterKey: MasterKey): IO<Unit>
}
