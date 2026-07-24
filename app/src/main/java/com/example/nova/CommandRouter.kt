package com.example.nova

import android.util.Log

object CommandRouter {

    fun execute(
        command: String,
        deps: NovaDeps
    ) {

        Log.d(
            "NOVA_ROUTER",
            "RECEIVED COMMAND = $command"
        )

        val cleaned =
            CommandNormalizer.normalize(command)

        Log.d(
            "NOVA_ROUTER",
            "NORMALIZED = $cleaned"
        )

        if (cleaned.isBlank()) {
            Log.d(
                "NOVA_ROUTER",
                "EMPTY COMMAND"
            )
            return
        }

        processCommand(
            cleaned,
            deps
        )
    }
}