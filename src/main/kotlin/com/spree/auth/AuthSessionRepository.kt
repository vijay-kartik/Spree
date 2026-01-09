package com.spree.auth

interface AuthSessionRepository {
    fun create(session: AuthSession)
    fun findByRefreshToken(refreshToken: String): AuthSession?
    fun deleteByUserAndDevice(userId: String, deviceId: String)
    fun deleteAllForUser(userId: String)
}
