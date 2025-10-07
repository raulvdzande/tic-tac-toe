package tictactoeonline.applogic.gamelogic

import tictactoeonline.models.game.GameMove

class TicTacToeGame(
    val gameField: GameField,
    val players: List<Player>,
    private val winLength: Int = 3
) {
    // Default not started
    private var gameState: GameState = GameState.NOT_STARTED

    // Default starting player is players[0] (player1)
    private var currentPlayer: Player = players[0]

    fun checkGameState(): GameState = gameState

    /**
     * When both players have names, set state to the current player's move.
     */
    /**
     * When at least one player has a name, set state to the current player's move.
     * Only show NOT_STARTED if no players have joined at all.
     */
    /**
     * Game starts when at least one player has joined.
     * The game always starts with player1's turn, regardless of which player joined first.
     */
    /**
     * Game starts when at least one player has joined.
     * The game always starts with player1's turn.
     */
    /**
     * Game starts when both players have joined.
     */
    fun updateGameState() {
        gameState = if (players.all { it.name.isNotEmpty() }) {
            // Both players present - check who should be current
            if (gameField.cells.all { row -> row.all { it == CellData.EMPTY_SYMBOL } }) {
                // Empty board = game hasn't started, always player1's turn
                currentPlayer = players[0]
                GameState.PLAYER1_MOVE
            } else {
                // Game in progress - use actual currentPlayer
                if (currentPlayer.id == 1) GameState.PLAYER1_MOVE else GameState.PLAYER2_MOVE
            }
        } else {
            GameState.NOT_STARTED
        }
    }

    /**
     * Explicitly set the starting player by id (1 or 2).
     * Also updates the state accordingly.
     */
    fun setStartingPlayer(id: Int) {
        currentPlayer = if (id == 1) players[0] else players[1]
        updateGameState()
    }

    fun getCurrentPlayer(): Player = currentPlayer

    /**
     * Play a move given GameMove.move like "(r,c)" (1-based).
     * Returns true if processed successfully, false otherwise.
     */
    fun playMoves(gameMove: GameMove): Boolean {
        // If game already ended
        if (gameState in listOf(GameState.PLAYER1_WON, GameState.PLAYER2_WON, GameState.DRAW)) return false

        // Parse move and validate
        val (row, col) = try {
            parseMove(gameMove.move)
        } catch (ex: Exception) {
            return false
        }

        // Bounds check
        if (row !in 1..gameField.height || col !in 1..gameField.width) return false
        if (!gameField.isCellEmpty(row, col)) return false

        // Apply move (convert 1-based to 0-based for internal array)
        gameField.setCell(row, col, currentPlayer.symbol)
        gameField.printField()

        // Check if the current player won with this move
        gameState = when {
            checkWin(currentPlayer) -> if (currentPlayer.id == 1) GameState.PLAYER1_WON else GameState.PLAYER2_WON
            checkDraw() -> GameState.DRAW
            else -> {
                // Switch to the next player and set their turn
                currentPlayer = if (currentPlayer == players[0]) players[1] else players[0]
                if (currentPlayer.id == 1) GameState.PLAYER1_MOVE else GameState.PLAYER2_MOVE
            }
        }

        return true
    }

    private fun parseMove(move: String): Pair<Int, Int> {
        val (x, y) = move.split(",")
        val row = x.removePrefix("(").trim().toInt()
        val col = y.removeSuffix(")").trim().toInt()
        return Pair(row, col)
    }

    private fun checkDraw(): Boolean {
        return gameField.cells.all { row -> row.all { it != CellData.EMPTY_SYMBOL } }
    }

    private fun checkWin(player: Player): Boolean {
        val h = gameField.height
        val w = gameField.width
        val s = player.symbol

        // Horizontal
        for (r in 0 until h) {
            var count = 0
            for (c in 0 until w) {
                count = if (gameField.cells[r][c] == s) count + 1 else 0
                if (count >= winLength) return true
            }
        }

        // Vertical
        for (c in 0 until w) {         // iterate columns
            var count = 0
            for (r in 0 until h) {     // iterate rows
                count = if (gameField.cells[r][c] == s) count + 1 else 0
                if (count >= winLength) return true
            }
        }

        // Diagonals (both directions)
        for (r in 0 until h) {
            for (c in 0 until w) {
                if (checkDiagonalFrom(r, c, 1, 1, s)) return true
                if (checkDiagonalFrom(r, c, 1, -1, s)) return true
            }
        }

        return false
    }

    private fun checkDiagonalFrom(startR: Int, startC: Int, dr: Int, dc: Int, symbol: String): Boolean {
        var r = startR
        var c = startC
        var count = 0
        val h = gameField.height
        val w = gameField.width
        while (r in 0 until h && c in 0 until w) {
            count = if (gameField.cells[r][c] == symbol) count + 1 else 0
            if (count >= winLength) return true
            r += dr
            c += dc
        }
        return false
    }
}