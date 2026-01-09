package com.spree

import com.spree.auth.AuthService
import com.spree.auth.InMemoryAuthSessionRepository
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import com.spree.plugins.*
import com.spree.user.InMemoryUserRepository

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    //init user repo, auth session repo, auth service here
    val userRepo = InMemoryUserRepository()
    val authSessionRepo = InMemoryAuthSessionRepository()
    val authService = AuthService()
    configureSerialization()
    configureRouting(userRepo, authSessionRepo, authService)
}
