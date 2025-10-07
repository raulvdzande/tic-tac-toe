package tictactoeonline.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import tictactoeonline.applogic.gamelogic.GameRoom
import tictactoeonline.applogic.gamelogic.GameState
import tictactoeonline.models.game.GameMove
import tictactoeonline.models.game.GameRequest
import tictactoeonline.models.games.PaginatedGamesResponse
import tictactoeonline.models.games.PaginatedMyGamesResponse

var gameList = mutableListOf<GameRoom>()

fun Application.configureGameRouting() {

    routing {
        authenticate("jwtAuth") {

            // Create a new Game
            post("/game") {
                val gameRequest = call.receive<GameRequest>()
                val principal = call.principal<JWTPrincipal>()
                val authenticatedUsername = principal!!.payload.getClaim("email").asString()

                if (gameRequest.player1 == authenticatedUsername || gameRequest.player2 == authenticatedUsername) {
                    val gameId = gameList.size + 1
                    val gameRoom = GameRoom(gameId, gameRequest.player1, gameRequest.player2, gameRequest.size, gameRequest.private)

                    // IMPORTANT: set creator BEFORE starting the game so starting player is correct
                    gameRoom.setCreator(authenticatedUsername)

                    gameList.add(gameRoom)
                    call.respond(gameRoom.startNewGame())
                } else {
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Creating a game failed"))
                }
            }

            // Get a list of all games (game rooms)
            get("/games") {
                val principal = call.principal<JWTPrincipal>()
                if (principal == null) {
                    call.respond(HttpStatusCode.Unauthorized, mapOf("status" to "Authentication required"))
                    return@get
                }

                // Get page parameter, default to 0
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 0
                val pageSize = 10

                // Get all public games
                val allGames = gameList.map { it.getGameRoomStatus() }

                val totalElements = allGames.size
                val totalPages = if (totalElements == 0) 1 else (totalElements + pageSize - 1) / pageSize

                // Calculate pagination
                val startIndex = page * pageSize
                val endIndex = minOf(startIndex + pageSize, totalElements)

                val content = if (startIndex < totalElements) {
                    allGames.subList(startIndex, endIndex)
                } else {
                    emptyList()
                }

                val response = PaginatedGamesResponse(
                    totalPages = totalPages,
                    totalElements = totalElements,
                    page = page,
                    size = pageSize,
                    numberOfElements = content.size,
                    content = content
                )

                call.respond(HttpStatusCode.OK, response)
            }

            get("/games/my") {
                val principal = call.principal<JWTPrincipal>()
                if (principal == null) {
                    call.respond(HttpStatusCode.Unauthorized, mapOf("status" to "Authentication required"))
                    return@get
                }

                val authenticatedUsername = principal.payload.getClaim("email").asString()

                // Get page parameter, default to 0
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 0
                val pageSize = 10

                // Filter games where the user is a player
                val myGames = gameList
                    .filter {
                        it.player1.name == authenticatedUsername ||
                                it.player2.name == authenticatedUsername
                    }
                    .map { it.getGameStatus() }

                val totalElements = myGames.size
                val totalPages = if (totalElements == 0) 1 else (totalElements + pageSize - 1) / pageSize

                // Calculate pagination
                val startIndex = page * pageSize
                val endIndex = minOf(startIndex + pageSize, totalElements)

                val content = if (startIndex < totalElements) {
                    myGames.subList(startIndex, endIndex)
                } else {
                    emptyList()
                }

                val response = PaginatedMyGamesResponse(
                    totalPages = totalPages,
                    totalElements = totalElements,
                    page = page,
                    size = pageSize,
                    numberOfElements = content.size,
                    content = content
                )

                call.respond(HttpStatusCode.OK, response)
            }

            // Join game
            // Join game with token (for private games)
            post("/game/{id}/join/{token}") {
                val gameId = call.parameters["id"]?.toIntOrNull()
                if (gameId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("status" to "Invalid game id"))
                    return@post
                }

                val token = call.parameters["token"]
                if (token == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("status" to "Invalid token"))
                    return@post
                }

                val gameRoom = gameList.firstOrNull { it.gameId == gameId }
                if (gameRoom == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("status" to "Game not found"))
                    return@post
                }

                // Verify the token matches the game's token
                val gameStatus = gameRoom.getGameStatus()
                if (gameStatus.token != token) {
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Joining the game failed"))
                    return@post
                }

                val principal = call.principal<JWTPrincipal>()
                val authenticatedUsername = principal!!.payload.getClaim("email").asString()

                val success = gameRoom.joinPlayer(authenticatedUsername)
                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("status" to "Joining the game succeeded"))
                } else {
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Joining the game failed"))
                }
            }

// Join game without token (no trailing slash)
            post("/game/{id}/join") {
                val gameId = call.parameters["id"]?.toIntOrNull()
                if (gameId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("status" to "Invalid game id"))
                    return@post
                }

                val gameRoom = gameList.firstOrNull { it.gameId == gameId }
                if (gameRoom == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("status" to "Game not found"))
                    return@post
                }

                val principal = call.principal<JWTPrincipal>()
                val authenticatedUsername = principal!!.payload.getClaim("email").asString()

                val success = gameRoom.joinPlayer(authenticatedUsername)
                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("status" to "Joining the game succeeded"))
                } else {
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Joining the game failed"))
                }
            }

// Join game without token (with trailing slash)
            post("/game/{id}/join/") {
                val gameId = call.parameters["id"]?.toIntOrNull()
                if (gameId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("status" to "Invalid game id"))
                    return@post
                }

                val gameRoom = gameList.firstOrNull { it.gameId == gameId }
                if (gameRoom == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("status" to "Game not found"))
                    return@post
                }

                val principal = call.principal<JWTPrincipal>()
                val authenticatedUsername = principal!!.payload.getClaim("email").asString()

                val success = gameRoom.joinPlayer(authenticatedUsername)
                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("status" to "Joining the game succeeded"))
                } else {
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Joining the game failed"))
                }
            }

// Join game with token (for private games)
            post("/game/{id}/join/{token}") {
                val gameId = call.parameters["id"]?.toIntOrNull()
                if (gameId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("status" to "Invalid game id"))
                    return@post
                }

                val token = call.parameters["token"]
                if (token == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("status" to "Invalid token"))
                    return@post
                }

                val gameRoom = gameList.firstOrNull { it.gameId == gameId }
                if (gameRoom == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("status" to "Game not found"))
                    return@post
                }

                // Verify the token matches the game's token
                val gameStatus = gameRoom.getGameStatus()
                if (gameStatus.token != token) {
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Joining the game failed"))
                    return@post
                }

                val principal = call.principal<JWTPrincipal>()
                val authenticatedUsername = principal!!.payload.getClaim("email").asString()

                val success = gameRoom.joinPlayer(authenticatedUsername)
                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("status" to "Joining the game succeeded"))
                } else {
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Joining the game failed"))
                }
            }

            get("/game/{id}/status") {
                val gameId = call.parameters["id"]?.toIntOrNull()
                if (gameId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("status" to "Invalid game id"))
                    return@get
                }

                val gameRoom = gameList.firstOrNull { it.gameId == gameId }
                if (gameRoom == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("status" to "Game not found"))
                    return@get
                }

                val principal = call.principal<JWTPrincipal>()
                if (principal == null) {
                    call.respond(HttpStatusCode.Unauthorized, mapOf("status" to "No JWT provided"))
                    return@get
                }

                val authenticatedUsername = principal.payload.getClaim("email").asString()

                // For public games, anyone can view
                // For private games, check if user is a player or can join
                val isAuthorized = !gameRoom.isPrivate ||
                        authenticatedUsername == gameRoom.player1.name ||
                        authenticatedUsername == gameRoom.player2.name ||
                        gameRoom.player1.name.isEmpty() ||
                        gameRoom.player2.name.isEmpty()

                if (!isAuthorized) {
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Failed to get game status"))
                    return@get
                }

                // Auto-join if viewing and not yet a player
                if (authenticatedUsername != gameRoom.player1.name &&
                    authenticatedUsername != gameRoom.player2.name) {
                    gameRoom.joinPlayer(authenticatedUsername)
                }

                call.respond(gameRoom.getGameStatus())
            }

            // Post Game move
            post("/game/{id}/move") {
                val gameId = call.parameters["id"]?.toIntOrNull()
                if (gameId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("status" to "Invalid game id"))
                    return@post
                }

                val gameRoom = gameList.firstOrNull { it.gameId == gameId }
                if (gameRoom == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("status" to "Game not found"))
                    return@post
                }

                val principal = call.principal<JWTPrincipal>()
                val authenticatedUsername = principal!!.payload.getClaim("email").asString()

                val gameMove = call.receive<GameMove>()

                if (authenticatedUsername != gameRoom.getCurrentPlayer() || gameRoom.getGameState() in listOf(
                        GameState.PLAYER1_WON,
                        GameState.PLAYER2_WON,
                        GameState.DRAW
                    )
                ) {
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "You have no rights to make this move"))
                } else {
                    val moveResult = gameRoom.processMove(gameMove)
                    if (moveResult.first) {
                        call.respond(HttpStatusCode.OK, moveResult.second)
                    } else {
                        call.respond(HttpStatusCode.BadRequest, moveResult.second)
                    }
                }
            }
        }
    }
}