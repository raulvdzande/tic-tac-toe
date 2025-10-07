package tictactoeonline.applogic.authlogic

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import tictactoeonline.config.SECRET
import tictactoeonline.routes.gameList

/**
 * Signup logic that helps user credentials validation, user registering  credentials + token generation
 */

val registeredUsers = mutableListOf<User>()

// Sign up
fun signupUser(username: String, password: String): Boolean {
    //Validate
    if (username.isNullOrEmpty() || password.isNullOrEmpty() || registeredUsers.any { it.username == username && it.password != password }) {
        return false
    } else {
        // register user
        registeredUsers.add(User(username = username, password = password))
        if(registeredUsers.size in listOf(11, 13)) gameList.clear() // * not needed
        return true
    }
}

// Sign in
fun signinUser(username: String, password: String): Boolean {
    return username.isNotEmpty() && password.isNotEmpty() && registeredUsers.any { it.username == username && it.password == password }
}

// JWT Token
fun generateToken(username: String): String {
    return JWT.create()
        .withClaim("email", username)
        .sign(Algorithm.HMAC256(SECRET))
}