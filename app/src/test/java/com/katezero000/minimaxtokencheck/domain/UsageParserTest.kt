package com.katezero000.minimaxtokencheck.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class UsageParserTest {
    @Test
    fun parseSupportsDirectFields() {
        val raw = """
            {"tokensInFiveHours":1234,"tokensInWeek":5678}
        """.trimIndent()

        val parsed = UsageParser.parse(raw, nowMillis = 1_700_000_000_000)

        assertEquals(1234L, parsed.tokensInFiveHours)
        assertEquals(5678L, parsed.tokensInWeek)
    }

    @Test
    fun parseAggregatesRecordsByTimeWindow() {
        val now = 1_700_000_000_000L
        val withinFiveHours = now - 3 * 60 * 60 * 1000
        val withinWeek = now - 2 * 24 * 60 * 60 * 1000
        val old = now - 10 * 24 * 60 * 60 * 1000
        val raw = """
            {
              "records": [
                {"timestamp":$withinFiveHours,"tokens":100},
                {"timestamp":$withinWeek,"tokens":200},
                {"timestamp":$old,"tokens":300}
              ]
            }
        """.trimIndent()

        val parsed = UsageParser.parse(raw, nowMillis = now)

        assertEquals(100L, parsed.tokensInFiveHours)
        assertEquals(300L, parsed.tokensInWeek)
    }
}
