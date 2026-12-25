package com.simoesctt.mahirkertas

import org.junit.Assert.*
import org.junit.Test

class ProGateTest {
    @Test fun freeTierLimits() {
        assertTrue(ProGate.allowed("Darjah 3", "Campuran Semua Topik", 0, false))
        assertTrue(ProGate.allowed("Darjah 1", "Perbendaharaan Kata", 2, false))
        assertFalse(ProGate.allowed("Darjah 4", "Campuran Semua Topik", 0, false))
        assertFalse(ProGate.allowed("Darjah 2", "Tatabahasa", 0, false))
        assertFalse(ProGate.allowed("Darjah 2", "Campuran Semua Topik", 3, false))
    }
    @Test fun proUnlocksEverything() {
        for (level in PaperGenerator.levels) for (topic in PaperGenerator.topics)
            assertTrue(ProGate.allowed(level, topic, 999, true))
        assertNull(ProGate.blockReason("Menengah 2", "Pemahaman", 999, true))
    }
    @Test fun blockReasons() {
        assertNotNull(ProGate.blockReason("Darjah 6", "Campuran Semua Topik", 0, false))
        assertNotNull(ProGate.blockReason("Darjah 2", "Peribahasa", 0, false))
        assertNotNull(ProGate.blockReason("Darjah 2", "Campuran Semua Topik", 3, false))
        assertNull(ProGate.blockReason("Darjah 2", "Campuran Semua Topik", 1, false))
    }
    @Test fun bogusAndExpiredCodesRejected() {
        assertNull(ProGate.unlockUntil("MK202612-AAAA-AAAA-AAAA", "202612"))
        assertNull(ProGate.unlockUntil("hello", "202612"))
        assertNull(ProGate.unlockUntil("", "202612"))
        // a real-format code for a past month is rejected even before hash check
        assertNull(ProGate.unlockUntil("MK202001-AAAA-AAAA-AAAA", "202612"))
    }
    @Test fun proActiveWindow() {
        assertTrue(ProGate.isProActive("202701", "202612"))
        assertTrue(ProGate.isProActive("202612", "202612"))
        assertFalse(ProGate.isProActive("202611", "202612"))
        assertFalse(ProGate.isProActive(null, "202612"))
    }
}
