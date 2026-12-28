package com.huanchengfly.tieba.post.ui.page.settings.block.blocklist

import org.junit.Assert.*
import org.junit.Test

class KeywordRuleTest {
    @Test fun noEmptyMatches() {
        assertEquals(listOf("one", "two"), parseKeywordRule(" one  two ", false))
        assertTrue(parseKeywordRule("   ", false).isEmpty())
        assertTrue(parseKeywordRule("   ", true).isEmpty())
    }

    @Test fun preservePatternSpacing() {
        val pattern = " a  b+ "
        assertEquals(listOf(pattern), parseKeywordRule(pattern, true))
    }

    @Test fun invalidOnlyInPatternMode() {
        assertTrue(parseKeywordRule("[", true).isEmpty())
        assertEquals(listOf("["), parseKeywordRule("[", false))
    }
}
