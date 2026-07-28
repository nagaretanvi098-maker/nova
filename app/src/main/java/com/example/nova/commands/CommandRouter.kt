package com.example.nova.commands

import android.util.Log

object CommandRouter {

    fun execute(
        command: String,
        deps: NovaDeps
    ) {

        Log.d(
            "NOVA_ROUTER",
            "RECEIVED = $command"
        )

        val normalized =
            CommandNormalizer.normalize(command)

        Log.d(
            "NOVA_ROUTER",
            "NORMALIZED = $normalized"
        )

        if (normalized.isBlank())
            return

        processCommand(
            normalized,
            deps
        )
    }
}