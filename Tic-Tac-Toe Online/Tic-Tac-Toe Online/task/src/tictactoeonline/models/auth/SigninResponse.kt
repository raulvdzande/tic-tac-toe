package tictactoeonline.models.auth

import kotlinx.serialization.Serializable

/**
 *  Sign in response model
 *
 *  response is sent in the following Json format
 * {
 *     "status": "Signed In",
 *     "token": <JWT token>
 * }
 * or
 * {
 *     "status": "Authorization failed"
 * }
 *
 *  @param status the status of the registration
 */

@Serializable
data class SigninResponse(val status: String, val token: String)