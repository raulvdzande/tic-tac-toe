package api

import kotlinx.serialization.Serializable

@Serializable
data class StartGameResponse(
    val status: String,
    val player1: String,
    val player2: String,
    val size: String,
)

@Serializable
data class GameStatusResponse(
    val game_status: String,
    val field: List<List<String>>? = null,
    val player1: String? = null,
    val player2: String? = null,
    val size: String? = null,
)

@Serializable
data class MoveResponse(
    val status: String,
)