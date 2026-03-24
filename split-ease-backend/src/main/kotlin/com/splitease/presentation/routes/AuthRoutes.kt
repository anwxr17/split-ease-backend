package com.splitease.presentation.routes

import com.splitease.application.user.AuthenticationException
import com.splitease.application.user.LoginUserUseCase
import com.splitease.application.user.DuplicateResourceException
import com.splitease.application.user.RegisterUserUseCase
import com.splitease.application.user.ValidationException
import com.splitease.presentation.dto.LoginRequest
import com.splitease.presentation.dto.LoginResponse
import com.splitease.presentation.dto.RegisterRequest
import com.splitease.presentation.dto.RegisterResponse
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.ContentConvertException
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes(
    registerUserUseCase: RegisterUserUseCase,
    loginUserUseCase: LoginUserUseCase
) {
    route("/auth") {
        post("/register") {
            try {
                val request = call.receive<RegisterRequest>()
                val user = registerUserUseCase(request)

                call.respond(
                    HttpStatusCode.Created,
                    RegisterResponse(
                        message = "User registered successfully.",
                        userId = user.id.toString()
                    )
                )
            } catch (exception: ContentConvertException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("message" to "Invalid request body."))
            } catch (exception: ValidationException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("message" to (exception.message ?: "Validation failed.")))
            } catch (exception: DuplicateResourceException) {
                call.respond(HttpStatusCode.Conflict, mapOf("message" to (exception.message ?: "Resource already exists.")))
            }
        }

        post("/login") {
            try {
                val request = call.receive<LoginRequest>()
                val user = loginUserUseCase(request)

                call.respond(
                    HttpStatusCode.OK,
                    LoginResponse(
                        message = "Login successful.",
                        userId = user.id.toString()
                    )
                )
            } catch (exception: ContentConvertException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("message" to "Invalid request body."))
            } catch (exception: ValidationException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("message" to (exception.message ?: "Validation failed.")))
            } catch (exception: AuthenticationException) {
                call.respond(HttpStatusCode.Unauthorized, mapOf("message" to (exception.message ?: "Invalid credentials.")))
            }
        }
    }
}
