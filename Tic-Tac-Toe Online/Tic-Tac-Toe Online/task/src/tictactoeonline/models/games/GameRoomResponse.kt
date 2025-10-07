package tictactoeonline.models.game

import kotlinx.serialization.Serializable
import java.util.concurrent.atomic.AtomicInteger

/**
 *  Games property response
 *
 *  @param game_id the unique game id starts from 1
 *  @param player1 <email of 1st player or "">
 *  @param player2 <email of 2nd player or "">
 *  @param size the game field size of the game
 */

private val ids = AtomicInteger(0)

@Serializable
data class GameRoomResponse(
    val game_id: Int,
    val player1: String,
    val player2: String,
    val size: String,
    val `private`: Boolean
)