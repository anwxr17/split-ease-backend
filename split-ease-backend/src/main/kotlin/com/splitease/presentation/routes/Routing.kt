package com.splitease.presentation.routes

import com.splitease.application.user.LoginUserUseCase
import com.splitease.application.user.RegisterUserUseCase
import com.splitease.infrastructure.database.dao.UserRepositoryImpl
import com.splitease.infrastructure.security.PasswordHasher
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    val userRepository = UserRepositoryImpl()
    val passwordHasher = PasswordHasher()
    val registerUserUseCase = RegisterUserUseCase(userRepository, passwordHasher)
    val loginUserUseCase = LoginUserUseCase(userRepository, passwordHasher)

    routing {
        get("/health") {
            call.respond(mapOf("status" to "ok"))
        }

        route("/api") {
            authRoutes(registerUserUseCase, loginUserUseCase)
        }
    }
}
