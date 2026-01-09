package com.spree.user

interface UserRepository {

    fun findByEmail(email: String): User?

    fun findById(userId: String): User?

    fun create(user: User): User
}
