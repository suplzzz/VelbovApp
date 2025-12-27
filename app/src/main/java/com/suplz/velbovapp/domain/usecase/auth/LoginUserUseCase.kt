package com.suplz.velbovapp.domain.usecase.auth

import com.suplz.velbovapp.domain.model.User
import com.suplz.velbovapp.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        return repository.login(email, password)
    }
}