package com.suplz.velbovapp.domain.repository

import com.suplz.velbovapp.domain.model.User

interface AuthRepository {
    suspend fun register(name: String, email: String, phone: String, password: String): Result<Unit>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun getCurrentUser(): User?
    suspend fun logout()
}