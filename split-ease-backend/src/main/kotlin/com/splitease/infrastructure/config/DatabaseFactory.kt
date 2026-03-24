package com.splitease.infrastructure.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init() {
        val host = System.getenv("POSTGRES_HOST") ?: error("POSTGRES_HOST is missing")
        val dbName = System.getenv("POSTGRES_DATABASE") ?: error("POSTGRES_DATABASE is missing")
        val user = System.getenv("POSTGRES_USER") ?: error("POSTGRES_USER is missing")
        val password = System.getenv("POSTGRES_PASSWORD") ?: error("POSTGRES_PASSWORD is missing")

        val jdbcUrl = "jdbc:postgresql://$host:5432/$dbName"

        val config = HikariConfig().apply {
            driverClassName = "org.postgresql.Driver"
            this.jdbcUrl = jdbcUrl
            username = user
            this.password = password
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)

        transaction {
            ensureUsersSchema()
            exec("SELECT 1;")
        }

        println("Database connected successfully.")
    }

    private fun Transaction.ensureUsersSchema() {
        exec(
            """
            ALTER TABLE users
            ADD COLUMN IF NOT EXISTS password_hash VARCHAR(255) NOT NULL DEFAULT '';
            """.trimIndent()
        )
    }
}
