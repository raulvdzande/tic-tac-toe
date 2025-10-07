package tictactoeonline.models.game

import kotlinx.serialization.Serializable

/**
 *  Game Status model for specific Game room(game)
 *
 *  Game status Response is sent in the following Json format
 * {
 *     "game_status": <status string>,
 *     "field": <Field array>,
 *     "player1": <Name of 1st player>,
 *     "player2": <Name of 2nd player>,
 *     "size": <Field size>
 * }
 *
 *  @param game_id the id of the Game room
 *  @param status the status of the game at that point of time
 *  @param player1 name of the first player
 *  @param player2 name of the second player
 *  @param size size of the game field
 */

@Serializable
data class GameStatus(
    val game_id: Int,
    val game_status: String,
    val field: List<List<String>>,
    val player1: String,
    val player2: String,
    val size: String,
    val `private`: Boolean,
    val token: String
)