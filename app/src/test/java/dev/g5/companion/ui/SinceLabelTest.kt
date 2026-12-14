package dev.g5.companion.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SinceLabelTest {
    private val min = 60_000L

    @Test
    fun `labels stay short enough for the stat column`() {
        assertEquals("Just now", sinceLabel(30_000))
        assertEquals("15 min", sinceLabel(15 * min))
        assertEquals("3 h", sinceLabel(3 * 60 * min))
        assertEquals("1 day", sinceLabel(24 * 60 * min))
        assertEquals("4 days", sinceLabel(4 * 24 * 60 * min))
    }
}
