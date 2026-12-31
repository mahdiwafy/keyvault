package com.mahdiwafy.keyvault.common.service.hibp.passwords.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.hibp.passwords.PasswordPwnageDataSourceLocal
import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.data.pwnage.PasswordBreach
import kotlinx.coroutines.CoroutineDispatcher

/**
 * @author Wafy
 */
class PasswordPwnageDataSourceLocalImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : PasswordPwnageDataSourceLocal {
    override fun put(
        entity: PasswordBreach,
    ): IO<Unit> = dbEffect { db ->
        db.passwordBreachQueries.insert(
            password = entity.password,
            count = entity.count,
            updatedAt = entity.updatedAt,
        )
    }

    override fun getOne(
        password: String,
    ): IO<PasswordBreach?> = dbEffect { db ->
        val model = db.passwordBreachQueries
            .getByPassword(password)
            .executeAsOneOrNull()
        model
    }

    override fun getMany(
        passwords: Collection<String>,
    ): IO<Map<String, PasswordBreach?>> = dbEffect { db ->
        val list = db.passwordBreachQueries
            .getByPasswords(passwords)
            .executeAsList()
        passwords
            .asSequence()
            .map { password ->
                val entity = list.firstOrNull { it.password == password }
                password to entity
            }
            .toMap()
    }

    override fun clear(): IO<Unit> = dbEffect { db ->
        db.passwordBreachQueries.deleteAll()
    }

    private fun <T> dbEffect(block: suspend (Database) -> T) = databaseManager
        .get()
        .effectMap(dispatcher, block)
}
