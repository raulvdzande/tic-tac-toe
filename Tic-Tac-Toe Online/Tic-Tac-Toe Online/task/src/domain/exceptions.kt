package domain

data class BadMoveException(
    val msg: String,
) : Exception(msg)