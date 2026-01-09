package com.spree.config

object JwtConfig {
    const val secret = "your-secret-key-change-this-in-production"
    const val issuer = "spree-server"
    const val audience = "spree-client"
    const val realm = "Spree API"
    const val accessTokenValidityMs = 60 *1000 * 15 // 24 hours
}
