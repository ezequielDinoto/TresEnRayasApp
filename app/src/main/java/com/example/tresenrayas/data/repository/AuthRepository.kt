package com.example.tresenrayas.data.repository

interface AuthRepository {
    // Devuelve el UID del usuario (inicia sesión anónima si hace falta)
    suspend fun signInAnonymously(): String
}