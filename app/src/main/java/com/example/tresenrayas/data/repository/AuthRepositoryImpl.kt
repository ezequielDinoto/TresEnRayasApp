package com.example.tresenrayas.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth
) : AuthRepository {

    override suspend fun signInAnonymously(): String {
        auth.currentUser?.let { return it.uid }   // ya había sesión: reutiliza el UID
        val result = auth.signInAnonymously().await()
        return result.user?.uid ?: error("No se pudo obtener el UID")
    }
}