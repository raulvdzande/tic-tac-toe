package tictactoeonline.applogic.gamelogic

/**
 *  Enum class that represents the status of the game at any time
 *
 *  GameState can have the following values depending on the current state of the game:
 *
 * game not started
 * 1st player's move
 * 2nd player's move
 * 1st player won
 * 2nd player won
 * draw
 */
enum class GameState(val value:String) {
    NOT_STARTED("game not started"),
    PLAYER1_MOVE("1st player's move"),
    PLAYER2_MOVE("2nd player's move"),
    PLAYER1_WON("1st player won"),
    PLAYER2_WON("2nd player won"),
    DRAW("draw"),
}