package tictactoeonline.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import tictactoeonline.config.REALM
import tictactoeonline.config.SECRET
import tictactoeonline.routes.configAuthorization
import tictactoeonline.routes.configureGameRouting

fun Application.configureRouting() {

    // ContentNegotiation plugin for JSON serialization
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            prettyPrint = true
            isLenient = true
        })
    }

    // JWT Authentication
    install(Authentication) {
        jwt("jwtAuth") {
            realm = REALM
            verifier(
                JWT.require(Algorithm.HMAC256(SECRET))
                    .build()
            )
            validate { credentials ->
                val email = credentials.payload.getClaim("email").asString()
                if (!email.isNullOrEmpty()) JWTPrincipal(credentials.payload) else null
            }
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, mapOf("status" to "Authorization failed"))
            }
        }
    }

    // Routing
    this.configureGameRouting()      // <-- call on Application receiver explicitly
    this.configAuthorization()       // <-- call on Application receiver explicitly
}