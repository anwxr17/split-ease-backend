package com.splitease.presentation.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val message: String,
    val userId: String
)
