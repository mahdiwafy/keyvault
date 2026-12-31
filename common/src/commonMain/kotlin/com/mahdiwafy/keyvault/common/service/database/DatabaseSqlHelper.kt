package com.mahdiwafy.keyvault.common.service.database

import app.cash.sqldelight.db.SqlDriver

interface DatabaseSqlHelper<Database> : DatabaseChangePassword {
    val driver: SqlDriver

    val database: Database
}
