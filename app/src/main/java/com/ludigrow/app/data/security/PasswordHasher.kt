package com.ludigrow.app.data.security

import androidx.compose.runtime.internal.StabilityInferred
import at.favre.lib.crypto.bcrypt.BCrypt

object PasswordHasher {
    private const val BCrypt_COST = 12

    fun hash(plainPassword: String): String{
        return BCrypt.withDefaults().hashToString(BCrypt_COST, plainPassword.toCharArray())
    }

    fun verify(plainPassword: String, hashedPassword: String): Boolean{
        val result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword)
        return result.verified
    }
}