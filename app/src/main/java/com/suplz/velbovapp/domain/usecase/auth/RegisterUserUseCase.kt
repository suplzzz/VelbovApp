package com.suplz.velbovapp.domain.usecase.auth

import com.suplz.velbovapp.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(name: String, email: String, phone: String, password: String, passwordConfirm: String): Result<Unit> {
        if (password != passwordConfirm) {
            return Result.failure(Exception("Пароли не совпадают"))
        }
        return repository.register(name, email, phone, password)
    }
}