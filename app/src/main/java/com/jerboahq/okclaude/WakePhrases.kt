package com.jerboahq.okclaude

/** The wake phrases and the pure logic that decides whether Vosk really heard one. */
object WakePhrases {
    val DEFAULT = listOf("ok claude", "hey claude", "ok ashley", "hey ashley")

    /**
     * Sound-alike decoys. With only the wake phrases to choose from, Vosk forces any
     * speech (a video, a conversation) onto the nearest phrase; decoys give near-misses
     * somewhere else to land.
     */
    val DECOYS = listOf(
        "okay", "hey", "hi", "oh", "cloud", "clouds", "clod", "close", "clothes", "claw", "clause",
        "clear", "code", "called", "glad", "played", "ash", "ashes", "actually", "asked", "lee",
        "hello", "yeah", "okay so", "the", "and", "a", "is", "it", "you", "i", "that",
    )

    /** Every word must be at least this sure. */
    const val MIN_CONFIDENCE = 0.85

    private val textField = Regex("\"text\"\\s*:\\s*\"([^\"]*)\"")
    private val confField = Regex("\"conf\"\\s*:\\s*([0-9.]+)")

    /** Vosk grammar: the phrases, the decoys, and [unk] for everything else. */
    fun grammar(phrases: List<String>): String =
        (phrases + DECOYS + "[unk]").joinToString(",", "[", "]") { "\"$it\"" }

    /**
     * True only when a final Vosk result (recognizer with setWords(true)) is exactly one
     * phrase, said on its own, with every word above [MIN_CONFIDENCE].
     */
    fun matches(voskJson: String, phrases: List<String> = DEFAULT): Boolean {
        val text = textField.find(voskJson)?.groupValues?.get(1)?.trim().orEmpty()
        if (text !in phrases) return false
        val confs = confField.findAll(voskJson).map { it.groupValues[1].toDouble() }.toList()
        return confs.size == text.split(" ").size && confs.all { it >= MIN_CONFIDENCE }
    }
}
