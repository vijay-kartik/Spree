package com.spree.auth

import java.time.Instant

data class AuthSession(
    val id: String,
    val userId: String,
    val deviceId: String,
    val refreshTokenHash: String,
    val expiresAt: Instant
)
