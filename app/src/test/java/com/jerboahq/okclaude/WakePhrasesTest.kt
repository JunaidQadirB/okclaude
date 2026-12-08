package com.jerboahq.okclaude

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WakePhrasesTest {
    private fun result(text: String, vararg conf: Double): String {
        val words = text.split(" ").filter { it.isNotEmpty() }
        val items = words.mapIndexed { i, w ->
            """{"conf" : ${conf.getOrElse(i) { 1.0 }}, "end" : 1.0, "start" : 0.5, "word" : "$w"}"""
        }
        return """{"result" : [${items.joinToString(", ")}], "text" : "$text"}"""
    }

    @Test fun matchesEveryPhraseSpokenAloneAndClearly() {
        for (p in WakePhrases.DEFAULT) assertTrue(p, WakePhrases.matches(result(p, 0.98, 0.97)))
    }

    @Test fun rejectsPhraseInsideLongerSpeech() {
        // A video talking: the phrase gets matched amid other sounds.
        assertFalse(WakePhrases.matches(result("[unk] hey claude", 1.0, 0.95, 0.95)))
        assertFalse(WakePhrases.matches(result("hey claude [unk]", 0.95, 0.95, 1.0)))
    }

    @Test fun rejectsLowConfidenceWords() {
        assertFalse(WakePhrases.matches(result("ok claude", 0.98, 0.6)))
        assertFalse(WakePhrases.matches(result("hey claude", 0.7, 0.99)))
    }

    @Test fun rejectsResultsWithoutWordConfidence() {
        assertFalse(WakePhrases.matches("""{"text" : "ok claude"}"""))
    }

    @Test fun rejectsDecoysUnknownAndEmpty() {
        assertFalse(WakePhrases.matches(result("ok cloud")))
        assertFalse(WakePhrases.matches(result("[unk]")))
        assertFalse(WakePhrases.matches("""{"text" : ""}"""))
    }

    @Test fun grammarHasPhrasesDecoysAndUnknown() {
        val g = WakePhrases.grammar(WakePhrases.DEFAULT)
        for (p in WakePhrases.DEFAULT) assertTrue(g.contains("\"$p\""))
        assertTrue(g.contains("\"cloud\""))
        assertTrue(g.endsWith("\"[unk]\"]"))
    }
}
