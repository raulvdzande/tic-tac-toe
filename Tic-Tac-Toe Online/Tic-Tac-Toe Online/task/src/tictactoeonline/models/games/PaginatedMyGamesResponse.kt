package tictactoeonline.models.games

import kotlinx.serialization.Serializable
import tictactoeonline.models.game.GameStatus

@Serializable
data class PaginatedMyGamesResponse(
    val totalPages: Int,
    val totalElements: Int,
    val page: Int,
    val size: Int,
    val numberOfElements: Int,
    val content: List<GameStatus>
)