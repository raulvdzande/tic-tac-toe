package tictactoeonline.models.game

import kotlinx.serialization.Serializable

/**
 *  Game request model
 *
 *  Request is received in the following Json format
 *  {
 *     "player1": "Carl",
 *     "player2": "Mike",
 *     "size": "4x3"
 * }
 *
 *  @param player1 name of the first player
 *  @param player2 name of the second player
 *  @param size size of the game field
 */

@Serializable
data class GameRequest(val player1: String = "", val player2: String = "", val size: String = "", val private: Boolean = false)