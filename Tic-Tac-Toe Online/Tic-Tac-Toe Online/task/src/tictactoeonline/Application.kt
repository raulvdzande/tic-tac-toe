package tictactoeonline

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import tictactoeonline.plugins.configureRouting

fun main() {
    embeddedServer(
        Netty,
        port = 28852,
        host = "0.0.0.0",
        module = Application::module
    ).start(wait = true)
}

fun Application.module(testing: Boolean = false) {
    // Configure Routing plugin
    configureRouting()
}
