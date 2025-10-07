package tictactoeonline.models.game

import kotlinx.serialization.Serializable

/**
 *  Game move model
 *
 *  Request is received in the following Json format
 *  {
 *     "move": "(2,3)"
 *  }
 *
 *  @param move the coordinates of the cell the current player moves to
 *
 */

@Serializable
data class GameMove(val move: String)