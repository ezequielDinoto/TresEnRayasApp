package com.example.tresenrayas.data.remote

import com.example.tresenrayas.data.remote.model.GameDto
import com.example.tresenrayas.domain.model.Game
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

// GameRemoteDataSource
class GameRemoteDataSource @Inject constructor(
    private val database: FirebaseDatabase
) {
    private val gamesRef = database.getReference("games")

    // Crea la partida y devuelve el ID generado por Firebase
    suspend fun createGame(gameDto: GameDto): String =
        suspendCoroutine { continuation ->
            val newRef = gamesRef.push()         // genera un ID único
            newRef.onDisconnect().removeValue()      // 👈 NUEVO

            newRef.setValue(gameDto)
                .addOnSuccessListener {
                    continuation.resume(newRef.key!!)
                }
                .addOnFailureListener {
                    continuation.resumeWithException(it)
                }
        }

    // Actualiza celdas y turno tras un movimiento
    suspend fun makeMove(
        gameId: String,
        index: Int,
        symbol: String,
        nextTurn: String,
        newStatus: String
    ) {
        suspendCoroutine { continuation ->
            val updates = mapOf(
                "cells/$index" to symbol,
                "currentTurn" to nextTurn,
                "status" to newStatus
            )
            gamesRef.child(gameId).updateChildren(updates)
                .addOnSuccessListener { continuation.resume(Unit) }
                .addOnFailureListener { continuation.resumeWithException(it) }
        }
    }


    // Agrega al jugador O a la partida
    suspend fun joinGame(gameId: String, playerOId: String, playerOName: String) {
        suspendCoroutine { continuation ->
            val gameRef = gamesRef.child(gameId)
            gameRef.onDisconnect().cancel()          // 👈 NUEVO

            val updates = mapOf(
                "playerOId" to playerOId,
                "playerOName" to playerOName,
                "status" to "PLAYING"
            )
            gameRef.updateChildren(updates)
                .addOnSuccessListener { continuation.resume(Unit) }
                .addOnFailureListener { continuation.resumeWithException(it) }
        }
    }


    fun observeOpenGames(): Flow<List<GameDto>> = callbackFlow {
        val query = gamesRef.orderByChild("status").equalTo("WAITING")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    child.getValue(GameDto::class.java)?.copy(id = child.key ?: "")
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }


    // Escucha cambios en tiempo real → devuelve un Flow
    fun observeGame(gameId: String): Flow<GameDto?> = callbackFlow<GameDto?> {
        val ref = gamesRef.child(gameId)

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    trySend(null)
                    return
                }
                val dto = snapshot.getValue(GameDto::class.java)
                    ?.copy(id = snapshot.key ?: "")
                if (dto != null) {
                    if (dto.status == "PLAYING") {
                        snapshot.ref.onDisconnect().cancel()
                    }
                    trySend(dto)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    private fun trySend(element: GameDto) {

    }

    //Cuando un jugador sale de la pantalla del juego, la partida termina y se borra. Son cuatro cambios, uno por capa.
    fun deleteGame(gameId: String) {
        gamesRef.child(gameId).removeValue()
    }


    fun resetGame(gameId: String) {
        val updates = mapOf(
            "cells" to List(9) { "EMPTY" },
            "currentTurn" to "X",
            "status" to "PLAYING"
        )
        gamesRef.child(gameId).updateChildren(updates)
    }
}
