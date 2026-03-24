package com.splitease.presentation.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterResponse(
    val message: String,
    val userId: String
)
