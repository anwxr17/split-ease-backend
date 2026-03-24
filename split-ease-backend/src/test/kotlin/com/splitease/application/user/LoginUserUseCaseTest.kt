package com.splitease.application.user

import com.splitease.domain.model.User
import com.splitease.domain.repository.UserRepository
import com.splitease.infrastructure.security.PasswordHasher
import com.splitease.presentation.dto.LoginRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import java.time.Instant
import java.util.UUID

class LoginUserUseCaseTest {
    private val passwordHasher = PasswordHasher()

    @Test
    fun `returns user when credentials are valid`() {
        val user = createUser(email = "anwar@example.com", password = "Password1")
        val repository = FakeUserRepository(user)
        val useCase = LoginUserUseCase(repository, passwordHasher)

        val result = runSuspend {
            useCase(LoginRequest(email = " anwar@example.com ", password = "Password1"))
        }

        assertEquals(user.id, result.id)
    }

    @Test
    fun `throws when password is invalid`() {
        val user = createUser(email = "anwar@example.com", password = "Password1")
        val repository = FakeUserRepository(user)
        val useCase = LoginUserUseCase(repository, passwordHasher)

        assertFailsWith<AuthenticationException> {
            runSuspend {
                useCase(LoginRequest(email = "anwar@example.com", password = "WrongPass1"))
            }
        }
    }

    @Test
    fun `throws when user is not found`() {
        val repository = FakeUserRepository(null)
        val useCase = LoginUserUseCase(repository, passwordHasher)

        assertFailsWith<AuthenticationException> {
            runSuspend {
                useCase(LoginRequest(email = "missing@example.com", password = "Password1"))
            }
        }
    }

    @Test
    fun `throws when email is blank`() {
        val repository = FakeUserRepository(null)
        val useCase = LoginUserUseCase(repository, passwordHasher)

        assertFailsWith<ValidationException> {
            runSuspend {
                useCase(LoginRequest(email = " ", password = "Password1"))
            }
        }
    }

    @Test
    fun `throws when password is blank`() {
        val repository = FakeUserRepository(null)
        val useCase = LoginUserUseCase(repository, passwordHasher)

        assertFailsWith<ValidationException> {
            runSuspend {
                useCase(LoginRequest(email = "anwar@example.com", password = " "))
            }
        }
    }

    private fun createUser(email: String, password: String): User = User(
        id = UUID.randomUUID(),
        name = "Anwar",
        email = email,
        phone = null,
        avatarUrl = null,
        passwordHash = passwordHasher.hash(password),
        createdAt = Instant.now()
    )

    private fun <T> runSuspend(block: suspend () -> T): T =
        kotlinx.coroutines.runBlocking { block() }

    private class FakeUserRepository(
        private val user: User?
    ) : UserRepository {
        override suspend fun findByEmail(email: String): User? = user?.takeIf { it.email == email }

        override suspend fun findByPhone(phone: String): User? = null

        override suspend fun create(user: User): User = user
    }
}
