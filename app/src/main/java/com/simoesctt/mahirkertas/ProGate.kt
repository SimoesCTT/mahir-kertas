package com.simoesctt.mahirkertas

/** v1.1 tier rules. Not wired into MainActivity in v1.0 (fully free launch). */
object ProGate {
    val freeLevels = setOf("Darjah 1", "Darjah 2", "Darjah 3")
    val freeTopics = setOf("Campuran", "Perbendaharaan Kata")
    const val FREE_PAPERS_PER_DAY = 3
    const val PRO_PRICE_USD_MONTH = 4.99

    fun allowed(level: String, topic: String, papersToday: Int, pro: Boolean): Boolean =
        pro || (level in freeLevels && topic in freeTopics && papersToday < FREE_PAPERS_PER_DAY)
}
