package com.example.nova.commands

import com.example.nova.commands.handlers.AppHandler
import com.example.nova.commands.handlers.FlashlightHandler
import com.example.nova.commands.handlers.MemoryHandler
import com.example.nova.commands.handlers.PhoneHandler
import com.example.nova.commands.handlers.ReminderHandler
import com.example.nova.commands.handlers.SearchHandler

fun processCommand(
    inputRaw: String,
    d: NovaDeps
) {

    val input =
        CommandNormalizer.normalize(inputRaw)

    val handled =

        ReminderHandler.handle(input, d) ||

                MemoryHandler.handle(input, d) ||

                SearchHandler.handle(input, d) ||

                PhoneHandler.handle(input, d) ||

                AppHandler.handle(input, d) ||

                FlashlightHandler.handle(input, d)

    if (!handled) {

        d.setStatus(
            "Unknown command"
        )

        d.speak(
            "I didn't understand that."
        )

    }

}