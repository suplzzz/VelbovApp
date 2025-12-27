package com.suplz.velbovapp.domain.repository

import com.suplz.velbovapp.domain.model.User

interface UserRepository {
    suspend fun getUserProfile(userId: Long): User?
    suspend fun updateUserProfile(userId: Long, name: String, phone: String): Result<Unit>
}