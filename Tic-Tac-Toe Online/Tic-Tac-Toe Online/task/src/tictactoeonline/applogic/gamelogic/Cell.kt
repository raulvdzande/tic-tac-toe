
/**
 *  A class that represents a Game field Cell
 *
 *  @param i y-axis coordinate
 *  @param j x-axis coordinate
 */
data class Cell(val i: Int, val j: Int) {
    override fun toString(): String {
        return "($i,$j)"
    }
}