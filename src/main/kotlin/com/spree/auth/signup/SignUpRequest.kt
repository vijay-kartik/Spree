package com.spree.auth.signup

import kotlinx.serialization.Serializable

@Serializable
data class SignUpRequest(
    val email: String,
    val password: String
)

@Serializable
data class SignupResponse(
    val userId: String
)

