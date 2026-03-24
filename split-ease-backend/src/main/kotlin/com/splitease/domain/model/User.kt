package com.splitease.domain.model

import java.time.Instant
import java.util.UUID

data class User(
    val id: UUID,
    val name: String,
    val email: String,
    val phone: String?,
    val avatarUrl: String?,
    val passwordHash: String,
    val createdAt: Instant
)
