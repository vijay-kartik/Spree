package com.spree.user

import java.util.concurrent.ConcurrentHashMap

class InMemoryUserRepository : UserRepository {

    /**
     * Primary storage keyed by user ID.
     */
    private val usersById = ConcurrentHashMap<String, User>()

    /**
     * Secondary index for fast lookup by email.
     * Email must be unique.
     */
    private val usersByEmail = ConcurrentHashMap<String, User>()

    override fun findByEmail(email: String): User? {
        return usersByEmail[email.lowercase()]
    }

    override fun findById(userId: String): User? {
        return usersById[userId]
    }

    override fun create(user: User): User {
        val normalizedEmail = user.email.lowercase()

        // Enforce uniqueness at repository level
        if (usersByEmail.containsKey(normalizedEmail)) {
            throw IllegalStateException("User with email already exists")
        }

        usersById[user.id] = user
        usersByEmail[normalizedEmail] = user

        return user
    }
}
