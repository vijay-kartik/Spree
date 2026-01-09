package com.spree.plugins

import com.spree.auth.AuthService
import com.spree.auth.AuthSessionRepository
import com.spree.auth.authRoutes
import com.spree.user.UserRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting(
    userRepo: UserRepository,
    authSessionRepo: AuthSessionRepository,
    authService: AuthService
) {
    routing {
        get("/") {
            call.respondText("Hello, Spree!")
        }
        
        get("/health") {
            call.respondText("OK")
        }

        authenticate("auth-jwt") {
            post("/auth/logout") {
                val principal = call.principal<JWTPrincipal>()!!
                val userId = principal.subject!!
                val deviceId = principal.getClaim("device_id", String::class)
                authSessionRepo.deleteByUserAndDevice(userId, deviceId!!)
                call.respond(HttpStatusCode.OK)
            }
        }
        authRoutes(authService, authSessionRepo, userRepo)
    }
}
