package tictactoeonline.models.auth

import kotlinx.serialization.Serializable

/**
 *  Signup/Signin request model
 *
 *  Request is send in the following Json format
 * {
 *     "email": "carl@example.com",
 *     "password": "1111"
 * }
 *
 *  @param email the email address of a player
 *  @param password the password for specific player
 */
@Serializable
data class SigningRequest(val email: String, val password: String)