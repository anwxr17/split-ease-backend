package com.splitease

import com.splitease.infrastructure.config.DatabaseFactory
import com.splitease.plugins.configureMonitoring
import com.splitease.plugins.configureSerialization
import com.splitease.presentation.routes.configureRouting
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    DatabaseFactory.init()
    configureSerialization()
    configureMonitoring()
    configureRouting()
}