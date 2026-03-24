package com.splitease.domain.repository

import com.splitease.domain.model.User

interface UserRepository {
    suspend fun findByEmail(email: String): User?
    suspend fun findByPhone(phone: String): User?
    suspend fun create(user: User): User
}
