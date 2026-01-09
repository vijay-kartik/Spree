package com.spree.user

import java.time.Instant

data class User(
    val id: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Instant
)
