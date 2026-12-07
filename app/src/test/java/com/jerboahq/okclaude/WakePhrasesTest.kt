package com.jerboahq.okclaude

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WakePhrasesTest {
    @Test fun matchesEveryPhraseInAFinalResult() {
        for (p in WakePhrases.DEFAULT) {
            assertTrue(p, WakePhrases.matches("""{"text" : "$p"}"""))
        }
    }

    @Test fun matchesPhraseInsideLongerText() {
        assertTrue(WakePhrases.matches("""{"text" : "[unk] hey claude"}"""))
    }

    @Test fun ignoresUnknownAndEmpty() {
        assertFalse(WakePhrases.matches("""{"text" : "[unk]"}"""))
        assertFalse(WakePhrases.matches("""{"text" : ""}"""))
        assertFalse(WakePhrases.matches("""{"text" : "claude"}"""))
    }

    @Test fun readsPartialResults() {
        assertTrue(WakePhrases.matches("""{"partial" : "ok ashley"}"""))
    }

    @Test fun grammarListsPhrasesPlusUnknown() {
        assertEquals(
            """["ok claude","hey claude","ok ashley","hey ashley","[unk]"]""",
            WakePhrases.grammar(WakePhrases.DEFAULT),
        )
    }
}
