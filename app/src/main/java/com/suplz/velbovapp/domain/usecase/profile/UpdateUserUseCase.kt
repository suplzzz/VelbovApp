package com.suplz.velbovapp.domain.usecase.profile

import com.suplz.velbovapp.domain.repository.AuthRepository
import com.suplz.velbovapp.domain.repository.UserRepository
import javax.inject.Inject

class UpdateUserUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(name: String, phone: String): Result<Unit> {
        val currentUser = authRepository.getCurrentUser() ?: return Result.failure(Exception("Пользователь не найден"))
        return userRepository.updateUserProfile(currentUser.id, name, phone)
    }
}