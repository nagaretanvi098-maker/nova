package com.example.nova.commands

object CommandNormalizer {

    fun normalize(input: String): String {

        var text = input
            .lowercase()
            .trim()

        // Wake words
        text = text.replace("hey nova,", "")
        text = text.replace("hey nova.", "")
        text = text.replace("hey nova", "")

        text = text.replace("nova,", "")
        text = text.replace("nova.", "")
        text = text.replace("nova", "")

        // Polite filler words
        text = text.replace("please", "")
        text = text.replace("can you", "")
        text = text.replace("could you", "")
        text = text.replace("would you", "")
        text = text.replace("will you", "")

        // Common phrases
        text = text.replace("i want you to", "")
        text = text.replace("help me", "")

        // Command synonyms
        text = text.replace("torch", "flashlight")
        text = text.replace("switch on", "turn on")
        text = text.replace("switch off", "turn off")

        // Cleanup spaces
        text = text.replace(
            Regex("\\s+"),
            " "
        )

        return text.trim()
    }
}