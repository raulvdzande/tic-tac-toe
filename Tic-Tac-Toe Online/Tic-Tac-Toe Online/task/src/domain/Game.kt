package domain

import api.GameStatusResponse
import api.StartGameResponse

class Game {
    private var player1 = DEFAULT_PLAYER1
    private var player2 = DEFAULT_PLAYER2
    private var grid = createDefaultGrid()
    private var status = GameStatus.GameNotStarted

    fun startGame(player1: String?, player2: String?, size: String?): StartGameResponse {
        if (player1 != null) this.player1 = player1
        if (player2 != null) this.player2 = player2
        if (size != null) {
            val (rows, cols) = parseSize(size)
            grid = MutableList(rows) { MutableList(cols) { Symbol.E } }
        }
        status = GameStatus.PlayerOneMove
        return StartGameResponse(
            status = "New game started",
            player1 = this.player1,
            player2 = this.player2,
            size = "${grid.size}x${grid.first().size}",
        )
    }

    fun getStatus(): GameStatusResponse {
        return if (status == GameStatus.GameNotStarted) {
            GameStatusResponse(game_status = GameStatus.GameNotStarted.text)
        } else GameStatusResponse(
            game_status = status.text,
            field = grid.map { row -> row.map { it.value } },
            player1 = this.player1,
            player2 = this.player2,
            size = "${grid.size}x${grid.first().size}",
        )
    }

    fun makeMove(move: String) {
        val (row, col) = parseMove(move)

        if (row !in 0 until grid.size || col !in 0 until grid.first().size || grid[row][col] != Symbol.E) {
            throw BadMoveException("Incorrect or impossible move")
        }

        grid[row][col] = if (status == GameStatus.PlayerOneMove) Symbol.X else Symbol.O

        updateGameStatus()
    }

    private fun parseSize(size: String?): Pair<Int, Int> {
        return try {
            val (rows, cols) = size?.split("x", ignoreCase = true)?.map { it.toInt() }
                ?: listOf(DEFAULT_GRID_SIZE, DEFAULT_GRID_SIZE)
            if (isValidGridSize(rows, cols)) {
                Pair(rows, cols)
            } else {
                Pair(DEFAULT_GRID_SIZE, DEFAULT_GRID_SIZE)
            }
        } catch (e: Exception) {
            Pair(DEFAULT_GRID_SIZE, DEFAULT_GRID_SIZE)
        }
    }

    private fun isValidGridSize(rows: Int, cols: Int): Boolean {
        return (rows > 0 && cols > 0) && (rows >= 3 || cols >= 3)
    }

    private fun parseMove(move: String): Pair<Int, Int> {
        return try {
            val (row, col) = move.removePrefix("(").removeSuffix(")").split(",").map {
                it.toInt() - 1
            }
            Pair(row, col)
        } catch (e: Exception) {
            throw BadMoveException("Incorrect or impossible move")
        }
    }

    private fun updateGameStatus() {
        val currSymbol = if (status == GameStatus.PlayerOneMove) Symbol.X else Symbol.O
        val rows = grid.size
        val cols = grid.first().size

        for (i in 0 until rows) {
            for (j in 0 until cols - 2) {
                if (grid[i][j] == currSymbol && grid[i][j + 1] == currSymbol && grid[i][j + 2] == currSymbol) {
                    status = when {
                        currSymbol == Symbol.X -> GameStatus.PlayerOneWon
                        else -> GameStatus.PlayerTwoWon
                    }
                    return
                }
            }
        }

        for (j in 0 until cols) {
            for (i in 0 until rows - 2) {
                if (grid[i][j] == currSymbol && grid[i + 1][j] == currSymbol && grid[i + 2][j] == currSymbol) {
                    status = when {
                        currSymbol == Symbol.X -> GameStatus.PlayerOneWon
                        else -> GameStatus.PlayerTwoWon
                    }
                    return
                }
            }
        }

        for (i in 0 until rows - 2) {
            for (j in 0 until cols - 2) {
                if (grid[i][j] == currSymbol && grid[i + 1][j + 1] == currSymbol && grid[i + 2][j + 2] == currSymbol) {
                    status = when {
                        currSymbol == Symbol.X -> GameStatus.PlayerOneWon
                        else -> GameStatus.PlayerTwoWon
                    }
                    return
                }
            }
        }

        for (i in 0 until rows - 2) {
            for (j in 2 until cols) {
                if (grid[i][j] == currSymbol && grid[i + 1][j - 1] == currSymbol && grid[i + 2][j - 2] == currSymbol) {
                    status = when {
                        currSymbol == Symbol.X -> GameStatus.PlayerOneWon
                        else -> GameStatus.PlayerTwoWon
                    }
                    return
                }
            }
        }

        if (grid.all { row -> row.all { it != Symbol.E }}) {
            status = GameStatus.Draw
            return
        }

        status = if (status == GameStatus.PlayerOneMove) GameStatus.PlayerTwoMove else GameStatus.PlayerOneMove
    }

    companion object {
        private const val DEFAULT_PLAYER1 = "Player1"
        private const val DEFAULT_PLAYER2 = "Player2"
        private const val DEFAULT_GRID_SIZE = 3

        fun createDefaultGrid(): MutableList<MutableList<Symbol>> {
            return MutableList(DEFAULT_GRID_SIZE) { MutableList(DEFAULT_GRID_SIZE) { Symbol.E } }
        }
    }
}