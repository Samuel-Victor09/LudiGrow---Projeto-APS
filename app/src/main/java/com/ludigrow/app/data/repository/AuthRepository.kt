package com.ludigrow.app.data.repository

import com.ludigrow.app.data.local.dao.UserDao
import com.ludigrow.app.data.local.entity.UserEntity
import com.ludigrow.app.data.security.PasswordHasher
import com.ludigrow.app.domain.model.UserRole

class AuthRepository(private val userDao: UserDao) {

    suspend fun register(
        name: String,
        email: String,
        plainPassword: String,
        role: UserRole
    ): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        val cleanName = name.trim()

        if (cleanName.isBlank() || cleanEmail.isBlank() || plainPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Preencha todos os campos (senha mín. 6 caracteres)."))
        }

        val existingUser = userDao.getUserByEmail(cleanEmail)
        if (existingUser != null) {
            return Result.failure(IllegalStateException("Este e-mail já está cadastrado."))
        }

        val newUser = UserEntity(
            name = cleanName,
            email = cleanEmail,
            passwordHash = PasswordHasher.hash(plainPassword),
            role = role
        )

        val generatedId = userDao.insertUser(newUser)
        return Result.success(newUser.copy(id = generatedId))
    }

    suspend fun login(email: String, plainPassword: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || plainPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("Informe e-mail e senha."))
        }

        val user = userDao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("Credenciais inválidas."))

        val isValid = PasswordHasher.verify(plainPassword, user.passwordHash)
        return if (isValid) {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("Credenciais inválidas."))
        }
    }
}