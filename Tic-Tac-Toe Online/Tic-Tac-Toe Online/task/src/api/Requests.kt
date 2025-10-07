package api

import kotlinx.serialization.Serializable

@Serializable
data class StartGameRequest(
    val player1: String?,
    val player2: String?,
    val size: String?,
)

@Serializable
data class MoveRequest(
    val move: String,
)