package tictactoeonline.models.auth

import kotlinx.serialization.Serializable

/**
 *  Signup response model
 *
 *  response is sent in the following Json format
 * {
 *     "status": "Signed Up"
 * }
 * or
 * {
 *     "status": "Registration failed"
 * }
 *
 *  @param status the status of the registration
 */

@Serializable
data class SignupResponse(val status: String)