package com.suplz.velbovapp.data.repository

import com.suplz.velbovapp.data.local.dao.UserDao
import com.suplz.velbovapp.data.local.entity.UserEntity
import com.suplz.velbovapp.data.mapper.toDomain
import com.suplz.velbovapp.data.prefs.SessionManager
import com.suplz.velbovapp.domain.model.User
import com.suplz.velbovapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first
import java.security.MessageDigest
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun register(name: String, email: String, phone: String, password: String): Result<Unit> {
        return try {
            val existing = userDao.getUserByEmail(email)
            if (existing != null) {
                return Result.failure(Exception("Этот E-mail уже зарегистрирован"))
            }
            val hash = hashPassword(password)
            val user = UserEntity(name = name, email = email, phone = phone, passwordHash = hash)
            val id = userDao.insertUser(user)
            sessionManager.saveUser(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(email: String, password: String): Result<User> {
        val user = userDao.getUserByEmail(email) ?: return Result.failure(Exception("Пользователь не найден"))
        if (user.passwordHash != hashPassword(password)) {
            return Result.failure(Exception("Неверный пароль"))
        }
        sessionManager.saveUser(user.id)
        return Result.success(user.toDomain())
    }

    override suspend fun getCurrentUser(): User? {
        val id = sessionManager.userId.first() ?: return null
        return userDao.getUserById(id)?.toDomain()
    }

    override suspend fun logout() {
        sessionManager.clearSession()
    }

    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}