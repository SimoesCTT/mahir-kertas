package com.simoesctt.mahirkertas

import org.junit.Assert.*
import org.junit.Test

class PaperGeneratorTest {
    @Test fun generatesFullPaperForEveryLevelAndTopic() {
        for (level in PaperGenerator.levels) for (topic in PaperGenerator.topics) {
            val p = PaperGenerator.generate(level, topic, 42L)
            assertEquals(20, p.mcqs.size)
            assertEquals(5, p.structured.size)
            p.mcqs.forEach { q ->
                assertEquals(4, q.options.size)
                assertEquals(4, q.options.toSet().size)
                assertTrue(q.answerIndex in 0..3)
            }
            assertEquals(20, p.mcqs.map { it.question }.toSet().size)
        }
    }
    @Test fun seedIsDeterministicAndFreshSeedDiffers() {
        val a = PaperGenerator.generate("Darjah 6", PaperGenerator.topics[0], 7L)
        val b = PaperGenerator.generate("Darjah 6", PaperGenerator.topics[0], 7L)
        val c = PaperGenerator.generate("Darjah 6", PaperGenerator.topics[0], 8L)
        assertEquals(a.mcqs.map { it.question }, b.mcqs.map { it.question })
        assertNotEquals(a.mcqs.map { it.question }, c.mcqs.map { it.question })
    }
    @Test fun textIncludesKeyOnlyWhenAsked() {
        val p = PaperGenerator.generate("Menengah 1", "Peribahasa", 3L)
        assertFalse(p.toText(false).contains("SKEMA JAWAPAN"))
        assertTrue(p.toText(true).contains("SKEMA JAWAPAN"))
    }
}
