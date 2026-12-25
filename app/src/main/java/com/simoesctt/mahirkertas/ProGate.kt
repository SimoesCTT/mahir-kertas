package com.simoesctt.mahirkertas

import java.security.MessageDigest

/**
 * Mahir Kertas Pro gating (v1.1).
 * Free: Darjah 1-3, Campuran + Perbendaharaan Kata, 3 papers/day.
 * Pro: US$4.99/month via Stripe; buyer is emailed a monthly unlock code
 * (format MKyyyymm-XXXX-XXXX-XXXX). Only SHA-256 hashes of the codes are
 * shipped in the app - the code list itself is private and never in the repo.
 * A code unlocks Pro until the end of its month. Offline check, no account.
 */
object ProGate {
    val freeLevels = setOf("Darjah 1", "Darjah 2", "Darjah 3")
    val freeTopics = setOf("Campuran Semua Topik", "Perbendaharaan Kata")
    const val FREE_PAPERS_PER_DAY = 3
    const val PRO_PRICE_USD_MONTH = 4.99
    const val STRIPE_PRO_URL = "https://buy.stripe.com/cNi5kwbuT4tP1Bn9XRbbG0x"

    // yyyymm -> SHA-256 of the normalised code (upper-case, dashes removed)
    private val codeHashes = mapOf(
        "202612" to "9f32c2ef412def33aa82b13f63307c060a2fb01eb57f49ba15e95fccf75b8f05",
        "202701" to "6dcab54c00f1cb5947f7a95ed856102763f53448690ba0e41bde3162250d25ee",
        "202702" to "46c229e11147cdb088def13584661ee633fa1a4b51b49f9066eed11c9d1e18b0",
        "202703" to "1ef7e1c840a9087e9a20077e44472eb97c3ed2c3aca09872d592ed64e43d9512",
        "202704" to "6994a6737dcf0af6fa157e4a20b1bfe60c242ece3ae83114fa5ee5ef70bb6a5b",
        "202705" to "fe6e3d4f8ae817df0baed25f02d2bbe883032e4d74138785a22db182ee506e3f",
        "202706" to "852a371c0c434bb44a3b26d680b412cb90dabe7dba3959c0d7cc9c3d087e27d1",
        "202707" to "6d3dd6c4d709ecdd0288a72e9e5fd8a5dd2acf8815144b28a2ac6ab801b54598",
        "202708" to "027dffedb8c0cd592f655bd70fdf52411f4e14db017336d8786b8457b79587e6",
        "202709" to "affcd5aa68698a5cff1da9f45e5b8fb60c004657ba755d55ec0209cfd9465dd9",
        "202710" to "248572e2046f61639289dfb80fef111904ed267ac90b9054415b8ee195b07d80",
        "202711" to "38d5364e35b2bad4472ae9ccffb5a2c79abe1e2f71ad3bfbf5c942e0b083606a",
        "202712" to "9d9995e1c6eb0dffe06f34d1797e95b44c824f86de7c855e593805e4bcf79210",
        "202801" to "0410a3b0f0df5d29d5ee3959af7e20e3dbac23c6780efa6aeb7a890eff37a622",
        "202802" to "9ba9f97c9d4ad2a63a6580d418a6373401fad10d6e1c7792a5f71c4f606f42e7",
        "202803" to "ef9d53510ede19689b5e019dd72a1a05230ebb9620395f16ba12896b7216fc3a",
        "202804" to "04a960d43268a21cefa6b14dd0f0930ec9b18fa6e864815c7f3628481c25d1d8",
        "202805" to "4de4675a93bb491c7112ead6802fd75b550c790c233dc2d614baffa9c51d5cd6",
        "202806" to "f631cc1e57cdc55c486fc8d2cf2f4d79ea749278e586b6f4d4ca5a56148d556f",
        "202807" to "5f871c91b316a59a303777a1088d4db775ac46b047863ba85ee8b08e3444cfa2",
        "202808" to "19a480f16142aa2d4343b94be73f649aaaae596971bac7d950a2790944974629",
        "202809" to "6f2bb1a9ff4cb585bce5a90029d262c999482a7b8d20a31aefa6e35dd16a920e",
        "202810" to "11352abb2d9844db8a4dace7f1e84ffad1a9d86696e1d0424090c271a289a135",
        "202811" to "7ddfe21425dba16aa80fef57297eb264e52126e63b5e2ed408a2f7f53f44bc2d",
        "202812" to "088f341ea363d90c78faf6827db5130543bd8edc22b8db6eb499857651752678",
        "202901" to "6db12a16867362b6ffb1a87c66c014d8957d61e314dd5e734d3f32353c00015b",
        "202902" to "e8b165c6dba0e715028a6dfe9b302e219aeaf8b749e2fb792387eacde4036751",
        "202903" to "317f2436de14cabf817f9e6e5d84fed282ce0f46adabc820000816d5d6218622",
        "202904" to "505f45526df0e217e404cfdca900be6add410a5ca2a98e292b386a6fc9d89b69",
        "202905" to "c70a9574e78fbaabbc3c0c33bd2b9d1d67fa2e41360018d41b4bd053c6480983",
        "202906" to "3dab9b2a7c6f851a18e8754af16438761efd748894fd695b9a1e59da9861ce6e",
        "202907" to "0cba24f423c8a8b91826bd5a926dd4a9aae77f375d51c163000c511a7591aaaf",
        "202908" to "3445b56efe187fd989faf8159abb0e9c5661a1bca6b9686ddea99412dc313680",
        "202909" to "083a4055d8924ebb9acdd8891a858ee319bcdf682ed445e23564a0914df03678",
        "202910" to "eb54bab88653eafc9f73bcb9d9ca678828dd84a7b2527372b635774d5e675194",
        "202911" to "3f60078b987601161e58486ce936bedf083c417949562e0f9572c894a651b79f",
        "202912" to "882cc1c04b7b330b591b4e9a1c479f09f85e016b5d6b98aa9c84faf9c57f1618"
    )

    fun allowed(level: String, topic: String, papersToday: Int, pro: Boolean): Boolean =
        pro || (level in freeLevels && topic in freeTopics && papersToday < FREE_PAPERS_PER_DAY)

    fun blockReason(level: String, topic: String, papersToday: Int, pro: Boolean): String? = when {
        pro -> null
        level !in freeLevels -> "Peringkat $level ialah ciri Pro. Percuma: Darjah 1-3. Naik taraf Pro US$4.99/sebulan untuk semua peringkat."
        topic !in freeTopics -> "Topik $topic ialah ciri Pro. Percuma: Campuran dan Perbendaharaan Kata. Naik taraf Pro US$4.99/sebulan untuk semua topik."
        papersToday >= FREE_PAPERS_PER_DAY -> "Had percuma 3 kertas sehari telah dicapai. Pro US$4.99/sebulan: kertas tanpa had."
        else -> null
    }

    /** Returns the unlock-until month (yyyymm) if [code] is a valid code for
     *  the current or a future month relative to [todayYyyymm], else null. */
    fun unlockUntil(code: String, todayYyyymm: String): String? {
        val norm = code.uppercase().filter { it.isLetterOrDigit() }
        if (!norm.startsWith("MK") || norm.length != 20) return null
        val ym = norm.substring(2, 8)
        if (ym < todayYyyymm) return null
        val expected = codeHashes[ym] ?: return null
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(norm.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return if (digest == expected) ym else null
    }

    fun isProActive(untilYyyymm: String?, todayYyyymm: String): Boolean =
        untilYyyymm != null && untilYyyymm >= todayYyyymm
}
