package tictactoeonline.routes

import io.ktor.server.application.*
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import tictactoeonline.applogic.authlogic.generateToken
import tictactoeonline.applogic.authlogic.signinUser
import tictactoeonline.applogic.authlogic.signupUser
import tictactoeonline.models.auth.SigninResponse
import tictactoeonline.models.auth.SigningRequest
import tictactoeonline.models.auth.SignupResponse

fun Application.configAuthorization() {
    routing {
        post("/signup") {
            try {
                val signupRequest = call.receive<SigningRequest>()
                val signupResult = signupUser(signupRequest.email, signupRequest.password)

                if (signupResult) {
                    // Success response
                    call.respond(HttpStatusCode.OK, SignupResponse("Signed Up"))
                } else {
                    // Failure response
                    call.respond(HttpStatusCode.Forbidden, SignupResponse("Registration failed"))
                }
            } catch (ex: Exception) {
                // Failure response
                call.respond(HttpStatusCode.Forbidden, SignupResponse("Registration failed"))
            }
        }

        post("/signin") {
            try {
                val signinRequest = call.receive<SigningRequest>()
                val signinResult = signinUser(signinRequest.email, signinRequest.password)

                if (signinResult) {
                    // Generate token
                    val token = generateToken(signinRequest.email)

                    // Success response
                    call.respond(HttpStatusCode.OK, SigninResponse("Signed In", token))

                } else {
                    // Failure response
                    call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Authorization failed"))
                }
            } catch (ex: Exception) {
                // Failure response
                call.respond(HttpStatusCode.Forbidden, mapOf("status" to "Authorization failed"))
            }
        }
    }
}
