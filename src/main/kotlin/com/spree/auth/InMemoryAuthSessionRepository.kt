package com.spree.auth

import org.mindrot.jbcrypt.BCrypt
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

class InMemoryAuthSessionRepository : AuthSessionRepository {

    /**
     * Primary storage keyed by session ID.
     */
    private val sessionsById =
        ConcurrentHashMap<String, AuthSession>()

    /**
     * Secondary index to support fast lookup by user + device.
     * Key format: "userId::deviceId"
     */
    private val sessionsByUserAndDevice =
        ConcurrentHashMap<String, String>() // maps to sessionId

    override fun create(session: AuthSession) {
        sessionsById[session.id] = session
        sessionsByUserAndDevice["${session.userId}::${session.deviceId}"] = session.id
    }

    override fun findByRefreshToken(refreshToken: String): AuthSession? {
        val now = Instant.now()

        return sessionsById.values.firstOrNull { session ->
            session.expiresAt.isAfter(now) &&
                    BCrypt.checkpw(refreshToken, session.refreshTokenHash)
        }
    }

    override fun deleteByUserAndDevice(userId: String, deviceId: String) {
        val compositeKey = "${userId}::${deviceId}"
        val sessionId = sessionsByUserAndDevice.remove(compositeKey)
            ?: return

        sessionsById.remove(sessionId)
    }

    override fun deleteAllForUser(userId: String) {
        val keysToRemove = sessionsByUserAndDevice.keys
            .filter { it.startsWith("$userId::") }

        keysToRemove.forEach { compositeKey ->
            val sessionId = sessionsByUserAndDevice.remove(compositeKey)
            if (sessionId != null) {
                sessionsById.remove(sessionId)
            }
        }
    }

    private fun key(userId: String, deviceId: String): String =
        "$userId::$deviceId"
}