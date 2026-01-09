package com.spree.auth
import com.spree.config.JwtConfig
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.*

class AuthService {

    fun generateAccessToken(userId: String, deviceId: String): String {
        val now = System.currentTimeMillis()

        return JWT.create()
            .withIssuer(JwtConfig.issuer)
            .withAudience(JwtConfig.audience)
            .withSubject(userId)
            .withClaim("device_id", deviceId)
            .withIssuedAt(Date(now))
            .withExpiresAt(Date(now + JwtConfig.accessTokenValidityMs))
            .sign(Algorithm.HMAC256(JwtConfig.secret))
    }

    fun generateRefreshToken(): String =
        UUID.randomUUID().toString()
}
