package tictactoeonline.applogic.gamelogic

import tictactoeonline.models.game.*
import java.util.UUID

class GameRoom(
    private val id: Int,
    private val player1Name: String,
    private val player2Name: String,
    private val size: String,
    val isPrivate: Boolean = false
) {
    val gameId: Int = id
    var player1: Player
    var player2: Player
    private var gameFieldSize: String
    private var gameField: GameField
    private var ticTacToeGame: TicTacToeGame

    init {
        // Setup Players
        player1 = Player(1, player1Name.ifEmpty { "" }, CellData.PLAYER1_SYMBOL)
        player2 = Player(2, player2Name.ifEmpty { "" }, CellData.PLAYER2_SYMBOL)

        // Setup Game Field size (rows x cols)
        var height = 3
        var width = 3
        if (size.isNotEmpty()) {
            val input = size.split("x")
            if (input.size == 2) {
                height = input[0].toIntOrNull() ?: 3
                width = input[1].toIntOrNull() ?: 3
            }
        }

        gameField = GameField(width = width, height = height)
        gameFieldSize = gameField.getGameFieldSize()

        // Create game instance and ensure its state reflects players / starting player
        ticTacToeGame = TicTacToeGame(gameField, listOf(player1, player2), 3)
        ticTacToeGame.updateGameState()
    }

    /**
     * Set the creator (authenticated user who created the game)
     */
    fun setCreator(email: String) {
        if (player1.name == email) ticTacToeGame.setStartingPlayer(1)
        else if (player2.name == email) ticTacToeGame.setStartingPlayer(2)
        ticTacToeGame.updateGameState()
    }

    fun startNewGame(): GameResponse {
        ticTacToeGame.updateGameState()
        return GameResponse(
            gameId,
            "New game started",
            player1.name,
            player2.name,
            gameFieldSize,
            isPrivate,   // use the renamed property
            ""           // token
        )
    }

    fun getGameRoomStatus(): GameRoomResponse {
        ticTacToeGame.updateGameState()
        return GameRoomResponse(
            gameId,
            player1.name,
            player2.name,
            gameFieldSize,
            isPrivate
        )
    }


    fun getGameStatus(): GameStatus {
        ticTacToeGame.updateGameState()
        return GameStatus(
            game_id = gameId,
            game_status = ticTacToeGame.checkGameState().value,
            field = gameField.cells.map { it.toList() },  // Convert Array<Array<String>> to List<List<String>>
            player1 = player1.name,
            player2 = player2.name,
            size = gameFieldSize,
            `private` = isPrivate,
            token = ""
        )
    }

    fun processMove(move: GameMove): Pair<Boolean, MoveStatus> {
        return if (ticTacToeGame.playMoves(move)) Pair(true, MoveStatus("Move done"))
        else Pair(false, MoveStatus("Incorrect or impossible move"))
    }

    fun joinPlayer(playerEmail: String): Boolean {
        return try {
            if (player1.name.isEmpty()) {
                ticTacToeGame.players[0].name = playerEmail
                player1.name = playerEmail
            } else if (player2.name.isEmpty()) {
                ticTacToeGame.players[1].name = playerEmail
                player2.name = playerEmail
            }
            ticTacToeGame.updateGameState()
            true
        } catch (ex: Exception) {
            false
        }
    }

    fun getCurrentPlayer(): String = ticTacToeGame.getCurrentPlayer().name
    fun getGameState(): GameState = ticTacToeGame.checkGameState()
}