package com.spree.auth

import com.spree.auth.login.LoginRequest
import com.spree.auth.login.RefreshRequest
import com.spree.auth.signup.SignUpRequest
import com.spree.user.User
import com.spree.user.UserRepository
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.mindrot.jbcrypt.BCrypt
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*

fun Route.authRoutes(
    authService: AuthService,
    authSessionRepo: AuthSessionRepository,
    userRepo: UserRepository
) {

    post("/auth/login") {
        println("Call got through")
        val req = call.receive<LoginRequest>()

        val user = userRepo.findByEmail(req.email)
            ?: return@post call.respond(HttpStatusCode.Unauthorized)

        // 1. Verify password
        if (!BCrypt.checkpw(req.password, user.passwordHash)) {
            return@post call.respond(HttpStatusCode.Unauthorized)
        }

        // 2. Generate tokens
        val refreshToken = authService.generateRefreshToken()
        val accessToken = authService.generateAccessToken(
            userId = user.id,
            deviceId = req.deviceId
        )

        // 3. Hash refresh token before storing
        val refreshTokenHash = BCrypt.hashpw(
            refreshToken,
            BCrypt.gensalt()
        )

        // 4. Build AuthSession object
        val session = AuthSession(
            id = UUID.randomUUID().toString(),
            userId = user.id,
            deviceId = req.deviceId,
            refreshTokenHash = refreshTokenHash,
            expiresAt = Instant.now().plus(30, ChronoUnit.DAYS)
        )

        // 5. Persist session
        authSessionRepo.create(session)

        // 6. Respond to client
        call.respond(
            mapOf(
                "accessToken" to accessToken,
                "refreshToken" to refreshToken
            )
        )
    }

    post("/auth/refresh") {
        val req = call.receive<RefreshRequest>()

        // Find session by comparing hashed refresh tokens
        val session = authSessionRepo.findByRefreshToken(req.refreshToken)
            ?: return@post call.respond(HttpStatusCode.Unauthorized)

        if (session.expiresAt.isBefore(Instant.now())) {
            authSessionRepo.deleteByUserAndDevice(session.userId, session.deviceId)
            return@post call.respond(HttpStatusCode.Unauthorized)
        }

        val newAccessToken = authService.generateAccessToken(
            userId = session.userId,
            deviceId = session.deviceId
        )

        call.respond(
            mapOf("accessToken" to newAccessToken)
        )
    }

    post("/auth/signup") {
        try {
            val req = call.receive<SignUpRequest>()
            println("Parsed request: $req")

            if (req.email.isBlank() || req.password.length < 8) {
                call.respond(HttpStatusCode.BadRequest, "Invalid email or password")
                return@post
            }

            if (userRepo.findByEmail(req.email) != null) {
                call.respond(
                    HttpStatusCode.Conflict,
                    "User already exists"
                )
                return@post
            }

            // 3. Hash password
            val passwordHash = BCrypt.hashpw(
                req.password,
                BCrypt.gensalt()
            )

            // 4. Create user
            val user = User(
                id = UUID.randomUUID().toString(),
                email = req.email,
                passwordHash = passwordHash,
                createdAt = Instant.now()
            )

            userRepo.create(user)

            // 5. (Optional) Auto-login after signup
            val deviceId = "signup-device" // client can pass this later
            val refreshToken = authService.generateRefreshToken()
            val accessToken = authService.generateAccessToken(user.id, deviceId)

            val refreshTokenHash = BCrypt.hashpw(
                refreshToken,
                BCrypt.gensalt()
            )

            val session = AuthSession(
                id = UUID.randomUUID().toString(),
                userId = user.id,
                deviceId = deviceId,
                refreshTokenHash = refreshTokenHash,
                expiresAt = Instant.now().plus(30, ChronoUnit.DAYS)
            )

            authSessionRepo.create(session)

            // 6. Respond
            call.respond(
                mapOf(
                    "userId" to user.id,
                    "accessToken" to accessToken,
                    "refreshToken" to refreshToken
                )
            )

        } catch (e: Exception) {
            e.printStackTrace()
            call.respond(
                HttpStatusCode.BadRequest,
                "Failed to parse request"
            )
        }

        // 2. Enforce uniqueness

    }
}
