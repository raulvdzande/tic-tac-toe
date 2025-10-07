package tictactoeonline.models.game

import kotlinx.serialization.Serializable

/**
 *  Game move status model
 *
 *  Request is sent in either the following Json format
 *  {
 *     "status": "Move done"
 * }
 *   or
 * {
 *     "status": "Incorrect or impossible move"
 * }
 *  @param status a message that informs the status of the move of the current player
 *
 */

@Serializable
data class MoveStatus(val status: String)