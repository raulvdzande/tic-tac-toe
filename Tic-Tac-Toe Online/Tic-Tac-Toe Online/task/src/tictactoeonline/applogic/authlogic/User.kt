package tictactoeonline.applogic.authlogic

import java.util.concurrent.atomic.AtomicInteger

/**
 *  User model for holding players authentication details
 *
 *  @param id user id automatically assigned when user registers
 *  @param username the username of registered player
 *  @param password the password of registered player
 */
private val ids = AtomicInteger(0)

data class User(val id: Int = ids.incrementAndGet(), var username: String, var password: String)