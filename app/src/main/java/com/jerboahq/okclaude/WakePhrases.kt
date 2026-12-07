package com.jerboahq.okclaude

/** The wake phrases and the pure logic that decides whether Vosk heard one. */
object WakePhrases {
    val DEFAULT = listOf("ok claude", "hey claude", "ok ashley", "hey ashley")

    private val textField = Regex("\"(?:text|partial)\"\\s*:\\s*\"([^\"]*)\"")

    /** Vosk grammar: only these phrases, everything else falls into [unk]. */
    fun grammar(phrases: List<String>): String =
        (phrases + "[unk]").joinToString(",", "[", "]") { "\"$it\"" }

    /** True when a Vosk result or partial-result JSON contains one of the phrases. */
    fun matches(voskJson: String, phrases: List<String> = DEFAULT): Boolean {
        val text = textField.find(voskJson)?.groupValues?.get(1)?.trim().orEmpty()
        if (text.isEmpty()) return false
        val padded = " $text "
        return phrases.any { padded.contains(" $it ") }
    }
}
