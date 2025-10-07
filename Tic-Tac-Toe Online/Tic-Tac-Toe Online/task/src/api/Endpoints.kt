package api

import domain.BadMoveException
import domain.Game
import io.ktor.server.application.*
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.gameEndpoints(
    game: Game
) {
    routing {
        route("/game") {
            post {
                val request = call.receive<StartGameRequest>()
                val response = game.startGame(request.player1, request.player2, request.size)
                call.respond(HttpStatusCode.OK, response)
            }
            get("status") {
                call.respond(HttpStatusCode.OK, game.getStatus())
            }
            post("move") {
                val request = call.receive<MoveRequest>()
                try {
                    game.makeMove(request.move)
                    call.respond(HttpStatusCode.OK, MoveResponse("Move done"))
                } catch (e: BadMoveException) {
                    call.respond(HttpStatusCode.BadRequest, MoveResponse(e.msg))
                }
            }
        }
    }
}
