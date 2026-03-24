package com.splitease.application.user

import com.splitease.domain.model.User
import com.splitease.domain.repository.UserRepository
import com.splitease.infrastructure.security.PasswordHasher
import com.splitease.presentation.dto.RegisterRequest
import java.time.Instant
import java.util.UUID

class RegisterUserUseCase(
    private val userRepository: UserRepository,
    private val passwordHasher: PasswordHasher
) {
    suspend operator fun invoke(request: RegisterRequest): User {
        val name = request.name.trim()
        val email = request.email.trim().lowercase()
        val password = request.password
        val phone = request.phone?.trim()?.takeIf { it.isNotEmpty() }

        validate(name, email, password)

        if (userRepository.findByEmail(email) != null) {
            throw DuplicateResourceException("Email is already in use.")
        }

        if (phone != null && userRepository.findByPhone(phone) != null) {
            throw DuplicateResourceException("Phone number is already in use.")
        }

        val user = User(
            id = UUID.randomUUID(),
            name = name,
            email = email,
            phone = phone,
            avatarUrl = null,
            passwordHash = passwordHasher.hash(password),
            createdAt = Instant.now()
        )

        return userRepository.create(user)
    }

    private fun validate(name: String, email: String, password: String) {
        if (name.isBlank()) {
            throw ValidationException("Name is required.")
        }

        if (email.isBlank()) {
            throw ValidationException("Email is required.")
        }

        if (!EMAIL_REGEX.matches(email)) {
            throw ValidationException("Email format is invalid.")
        }

        if (password.isBlank()) {
            throw ValidationException("Password is required.")
        }

        if (password.length < 8) {
            throw ValidationException("Password must be at least 8 characters long.")
        }

        if (!password.any(Char::isUpperCase)) {
            throw ValidationException("Password must contain at least 1 uppercase letter.")
        }

        if (!password.any(Char::isDigit)) {
            throw ValidationException("Password must contain at least 1 number.")
        }
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
    }
}

class ValidationException(message: String) : RuntimeException(message)

class DuplicateResourceException(message: String) : RuntimeException(message)
