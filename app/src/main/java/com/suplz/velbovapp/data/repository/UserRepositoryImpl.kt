package com.suplz.velbovapp.data.repository

import com.suplz.velbovapp.data.local.dao.UserDao
import com.suplz.velbovapp.data.mapper.toDomain
import com.suplz.velbovapp.domain.model.User
import com.suplz.velbovapp.domain.repository.UserRepository
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : UserRepository {

    override suspend fun getUserProfile(userId: Long): User? {
        return userDao.getUserById(userId)?.toDomain()
    }

    override suspend fun updateUserProfile(userId: Long, name: String, phone: String): Result<Unit> {
        return try {
            userDao.updateUser(userId, name, phone)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}