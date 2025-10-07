package tictactoeonline.applogic.gamelogic

/**
 * GameField(width, height)
 * width  = number of columns
 * height = number of rows
 */
class GameField(val width: Int, val height: Int) {

    // cells[row][col] → height rows, width columns
    val cells: Array<Array<String>> = Array(height) { Array(width) { CellData.EMPTY_SYMBOL } }

    // API is 1-based: (row, col)
    fun setCell(row: Int, col: Int, value: String) {
        cells[row - 1][col - 1] = value
    }

    fun isCellEmpty(row: Int, col: Int): Boolean {
        return cells[row - 1][col - 1] == CellData.EMPTY_SYMBOL
    }

    fun printField() {
        cells.forEach { row ->
            println(row.joinToString(" | "))
        }
    }

    // return as "rows x cols"
    fun getGameFieldSize(): String {
        return "${height}x${width}"
    }
}