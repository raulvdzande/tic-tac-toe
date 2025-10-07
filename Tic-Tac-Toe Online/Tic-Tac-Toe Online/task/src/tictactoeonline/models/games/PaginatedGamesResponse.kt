package tictactoeonline.models.games

import kotlinx.serialization.Serializable
import tictactoeonline.models.game.GameRoomResponse

@Serializable
data class PaginatedGamesResponse(
    val totalPages: Int,
    val totalElements: Int,
    val page: Int,
    val size: Int,
    val numberOfElements: Int,
    val content: List<GameRoomResponse>
)