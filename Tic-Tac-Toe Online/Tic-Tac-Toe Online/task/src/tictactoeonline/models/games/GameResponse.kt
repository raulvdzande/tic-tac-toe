package tictactoeonline.models.game

import kotlinx.serialization.Serializable

/**
 *  Game room creation response model
 *
 *  Response is sent in the following Json format
 * {
 *     "game_id": <new game id>,
 *     "status": "New game started",
 *     "player1": <Name of 1st player>,
 *     "player2": <Name of 2nd player>,
 *     "size": <Field size>
 * }
 *  @param game_id the unique game id starts from 1
 *  @param status the status of the game at that point of time
 *  @param player1 name of the first player
 *  @param player2 name of the second player
 *  @param size size of the game field
 */

@Serializable
data class GameResponse(
    val game_id: Int,
    val status: String,
    val player1: String,
    val player2: String,
    val size: String,
    val `private`: Boolean,
    val token: String = ""
)
