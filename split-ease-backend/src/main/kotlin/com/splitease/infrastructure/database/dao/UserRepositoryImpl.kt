package com.splitease.infrastructure.database.dao

import com.splitease.application.user.DuplicateResourceException
import com.splitease.domain.model.User
import com.splitease.domain.repository.UserRepository
import com.splitease.infrastructure.database.tables.UsersTable
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.exceptions.ExposedSQLException
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.andWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.postgresql.util.PSQLException

class UserRepositoryImpl : UserRepository {
    override suspend fun findByEmail(email: String): User? = newSuspendedTransaction(Dispatchers.IO) {
        UsersTable
            .selectAll()
            .andWhere { UsersTable.email eq email }
            .map(::toUser)
            .singleOrNull()
    }

    override suspend fun findByPhone(phone: String): User? = newSuspendedTransaction(Dispatchers.IO) {
        UsersTable
            .selectAll()
            .andWhere { UsersTable.phone eq phone }
            .map(::toUser)
            .singleOrNull()
    }

    override suspend fun create(user: User): User = try {
        newSuspendedTransaction(Dispatchers.IO) {
            UsersTable.insert {
                it[id] = user.id
                it[name] = user.name
                it[email] = user.email
                it[phone] = user.phone
                it[avatarUrl] = user.avatarUrl
                it[passwordHash] = user.passwordHash
                it[createdAt] = user.createdAt
            }

            user
        }
    } catch (exception: ExposedSQLException) {
        throw mapDuplicateException(exception)
    }

    private fun toUser(row: ResultRow): User = User(
        id = row[UsersTable.id],
        name = row[UsersTable.name],
        email = row[UsersTable.email],
        phone = row[UsersTable.phone],
        avatarUrl = row[UsersTable.avatarUrl],
        passwordHash = row[UsersTable.passwordHash],
        createdAt = row[UsersTable.createdAt]
    )

    private fun mapDuplicateException(exception: ExposedSQLException): Throwable {
        val postgresException = exception.causeSequence().filterIsInstance<PSQLException>().firstOrNull()
        if (postgresException?.sqlState == "23505") {
            val message = postgresException.message.orEmpty().lowercase()

            return when {
                "email" in message -> DuplicateResourceException("Email is already in use.")
                "phone" in message -> DuplicateResourceException("Phone number is already in use.")
                else -> DuplicateResourceException("A user with the same email or phone already exists.")
            }
        }

        return exception
    }

    private fun Throwable.causeSequence(): Sequence<Throwable> = generateSequence(this) { it.cause }
}
