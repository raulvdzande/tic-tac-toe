package domain

enum class Symbol(val value: String) {
    X("X"),
    O("O"),
    E(" "),
}

enum class GameStatus(val text: String) {
    GameNotStarted("game not started"),
    PlayerOneMove("1st player's move"),
    PlayerTwoMove("2nd player's move"),
    PlayerOneWon("1st player won"),
    PlayerTwoWon("2nd player won"),
    Draw("draw")
}