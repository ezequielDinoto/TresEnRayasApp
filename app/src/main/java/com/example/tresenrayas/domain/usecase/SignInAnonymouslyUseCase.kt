package com.example.tresenrayas.domain.usecase

import com.example.tresenrayas.data.repository.AuthRepository
import javax.inject.Inject

class SignInAnonymouslyUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): String = repository.signInAnonymously()
}