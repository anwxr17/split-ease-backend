package com.splitease.application.user

import com.splitease.domain.model.User
import com.splitease.domain.repository.UserRepository
import com.splitease.infrastructure.security.PasswordHasher
import com.splitease.presentation.dto.LoginRequest

class LoginUserUseCase(
    private val userRepository: UserRepository,
    private val passwordHasher: PasswordHasher
) {
    suspend operator fun invoke(request: LoginRequest): User {
        val email = request.email.trim().lowercase()
        val password = request.password

        validate(email, password)

        val user = userRepository.findByEmail(email)
            ?: throw AuthenticationException("Invalid email or password.")

        if (!passwordHasher.verify(password, user.passwordHash)) {
            throw AuthenticationException("Invalid email or password.")
        }

        return user
    }

    private fun validate(email: String, password: String) {
        if (email.isBlank()) {
            throw ValidationException("Email is required.")
        }

        if (password.isBlank()) {
            throw ValidationException("Password is required.")
        }
    }
}

class AuthenticationException(message: String) : RuntimeException(message)
