package com.simoesctt.mahirkertas

import kotlin.random.Random

data class Mcq(val question: String, val options: List<String>, val answerIndex: Int, val explanation: String)
data class Paper(val title: String, val level: String, val topic: String, val mcqs: List<Mcq>, val structured: List<Pair<String, String>>) {
    fun toText(includeKey: Boolean): String = buildString {
        appendLine(title); appendLine("Peringkat: $level    Topik: $topic")
        appendLine("Nama: ______________________    Kelas: __________    Tarikh: __________")
        appendLine(); appendLine("BAHAGIAN A — Aneka Pilihan (pilih jawapan yang paling sesuai)")
        mcqs.forEachIndexed { i, q ->
            appendLine(); appendLine("${i + 1}. ${q.question}")
            q.options.forEachIndexed { j, o -> appendLine("   ${'A' + j}. $o") }
        }
        appendLine(); appendLine("BAHAGIAN B — Soalan Berstruktur")
        structured.forEachIndexed { i, (q, _) -> appendLine(); appendLine("${i + 1}. $q"); appendLine("   ______________________________________________") }
        if (includeKey) {
            appendLine(); appendLine("SKEMA JAWAPAN")
            mcqs.forEachIndexed { i, q -> appendLine("${i + 1}. ${'A' + q.answerIndex} — ${q.options[q.answerIndex]}. ${q.explanation}") }
            appendLine(); appendLine("Bahagian B (cadangan jawapan):")
            structured.forEachIndexed { i, (_, a) -> appendLine("${i + 1}. $a") }
        }
        appendLine(); appendLine("Mahir Kertas — Siri Mahir Bahasa Melayu (OLYSSIPO). Bahan asal untuk latihan; bukan kertas rasmi MOE/SEAB.")
    }
}

object PaperGenerator {
    val levels = listOf("Darjah 1","Darjah 2","Darjah 3","Darjah 4","Darjah 5","Darjah 6","Menengah 1","Menengah 2")
    val topics = listOf("Campuran Semua Topik","Perbendaharaan Kata","Tatabahasa","Peribahasa","Penjodoh Bilangan","Pemahaman")

    // tier 0 = Darjah1-2, 1 = Darjah3-4, 2 = Darjah5-6, 3 = Menengah
    private data class Item(val tier: Int, val topic: String, val q: String, val answer: String, val distractors: List<String>, val why: String)

    private fun sinonim(tier: Int, word: String, syn: String, d: List<String>) =
        Item(tier, "Perbendaharaan Kata", "Apakah sinonim bagi perkataan \"$word\"?", syn, d, "\"$syn\" bermaksud sama atau hampir sama dengan \"$word\".")
    private fun antonim(tier: Int, word: String, ant: String, d: List<String>) =
        Item(tier, "Perbendaharaan Kata", "Apakah antonim bagi perkataan \"$word\"?", ant, d, "\"$ant\" ialah lawan bagi \"$word\".")
    private fun penjodoh(tier: Int, noun: String, cls: String, d: List<String>) =
        Item(tier, "Penjodoh Bilangan", "Pilih penjodoh bilangan yang betul: \"Se_____ $noun\"", cls, d, "Penjodoh bilangan bagi $noun ialah \"$cls\".")
    private fun peribahasa(tier: Int, p: String, meaning: String, d: List<String>) =
        Item(tier, "Peribahasa", "Apakah maksud peribahasa \"$p\"?", meaning, d, "Maksudnya: $meaning.")
    private fun tatabahasa(tier: Int, q: String, a: String, d: List<String>, why: String) =
        Item(tier, "Tatabahasa", q, a, d, why)

    private val bank: List<Item> = listOf(
        // Perbendaharaan kata — sinonim/antonim
        sinonim(0,"gembira","suka",listOf("sedih","marah","letih")),
        sinonim(0,"besar","luas",listOf("kecil","sempit","pendek")),
        sinonim(0,"cepat","pantas",listOf("lambat","perlahan","diam")),
        sinonim(0,"cantik","indah",listOf("hodoh","kotor","gelap")),
        sinonim(0,"berani","gagah",listOf("takut","lemah","malu")),
        antonim(0,"panas","sejuk",listOf("hangat","terik","kering")),
        antonim(0,"tinggi","rendah",listOf("panjang","lebar","tebal")),
        antonim(0,"rajin","malas",listOf("pandai","kuat","cepat")),
        antonim(0,"siang","malam",listOf("pagi","petang","tengah hari")),
        antonim(0,"buka","tutup",listOf("angkat","tolak","tarik")),
        sinonim(1,"bijak","pandai",listOf("bodoh","nakal","sombong")),
        sinonim(1,"sayang","kasih",listOf("benci","marah","cemburu")),
        sinonim(1,"jalan","laluan",listOf("dinding","bumbung","lantai")),
        sinonim(1,"berkata","berucap",listOf("berdiam","mendengar","melihat")),
        sinonim(1,"susah","payah",listOf("senang","mudah","ringan")),
        antonim(1,"kaya","miskin",listOf("mewah","berjaya","terkenal")),
        antonim(1,"awal","lewat",listOf("pantas","segera","tepat")),
        antonim(1,"berani","penakut",listOf("gagah","perkasa","tabah")),
        antonim(1,"penuh","kosong",listOf("padat","sesak","berat")),
        antonim(1,"dekat","jauh",listOf("hampir","rapat","bersebelahan")),
        sinonim(2,"tekun","bersungguh-sungguh",listOf("sambil lewa","tergesa-gesa","bermain-main")),
        sinonim(2,"waspada","berhati-hati",listOf("cuai","lalai","terburu-buru")),
        sinonim(2,"masyhur","terkenal",listOf("terpinggir","tersembunyi","dilupakan")),
        sinonim(2,"azim","tekad yang kuat",listOf("keraguan","kelemahan","ketakutan")),
        sinonim(2,"lestari","berkekalan",listOf("sementara","rosak","hilang")),
        antonim(2,"sederhana","berlebihan",listOf("seimbang","biasa","cukup")),
        antonim(2,"telus","kabur",listOf("jelas","nyata","terang")),
        antonim(2,"gigih","putus asa",listOf("tabah","cekal","berusaha")),
        antonim(2,"harmoni","bercelaru",listOf("sejahtera","aman","mesra")),
        antonim(2,"jimat","boros",listOf("cermat","berhemat","berjaga-jaga")),
        sinonim(3,"wibawa","pengaruh dan kehormatan",listOf("kelemahan diri","kekayaan semata-mata","populariti sementara")),
        sinonim(3,"iltizam","komitmen yang bersungguh-sungguh",listOf("sikap acuh tak acuh","janji kosong","keputusan tergesa-gesa")),
        sinonim(3,"muafakat","persetujuan bersama",listOf("pertikaian","keputusan sepihak","salah faham")),
        sinonim(3,"saksama","adil dan seimbang",listOf("berat sebelah","memihak","sewenang-wenangnya")),
        sinonim(3,"tuntas","lengkap dan menyeluruh",listOf("separuh jalan","terbatas","samar-samar")),
        antonim(3,"konsisten","berubah-ubah",listOf("tetap","tekal","berterusan")),
        antonim(3,"objektif","subjektif",listOf("berasaskan fakta","tidak memihak","terbuka")),
        antonim(3,"proaktif","reaktif",listOf("mendahului","bersedia awal","berinisiatif")),
        antonim(3,"integriti","kecurangan",listOf("kejujuran","amanah","ketelusan")),
        antonim(3,"dinamik","statik",listOf("aktif","berkembang","bertenaga")),

        // Penjodoh bilangan
        penjodoh(0,"buku","buah",listOf("ekor","helai","batang")),
        penjodoh(0,"kucing","ekor",listOf("buah","keping","utas")),
        penjodoh(0,"kertas","helai",listOf("ekor","biji","utas")),
        penjodoh(0,"pensel","batang",listOf("helai","ekor","keping")),
        penjodoh(0,"telur","biji",listOf("batang","helai","ekor")),
        penjodoh(1,"kereta","buah",listOf("ekor","utas","helai")),
        penjodoh(1,"rantai","utas",listOf("buah","batang","keping")),
        penjodoh(1,"roti","keping",listOf("ekor","utas","batang")),
        penjodoh(1,"bunga","kuntum",listOf("helai","biji","ekor")),
        penjodoh(1,"surat","pucuk",listOf("buah","batang","utas")),
        penjodoh(2,"kapal","buah",listOf("ekor","helai","utas")),
        penjodoh(2,"cincin","bentuk",listOf("buah","keping","batang")),
        penjodoh(2,"gunting","bilah",listOf("helai","ekor","utas")),
        penjodoh(2,"pisang","sikat",listOf("buah","biji","helai")),
        penjodoh(2,"anggur","gugus",listOf("sikat","keping","batang")),
        penjodoh(3,"pantun","rangkap",listOf("pucuk","kuntum","bilah")),
        penjodoh(3,"benang","lembar",listOf("utas","bentuk","gugus")),
        penjodoh(3,"gunung","buah",listOf("ekor","bilah","rangkap")),
        penjodoh(3,"sungai","batang",listOf("helai","kuntum","pucuk")),
        penjodoh(3,"api","puntung",listOf("bilah","lembar","sikat")),

        // Peribahasa
        peribahasa(0,"bagai aur dengan tebing","saling membantu antara satu sama lain",listOf("bermusuhan","tidak peduli","berjalan jauh")),
        peribahasa(0,"rajin pangkal pandai","kerajinan membawa kepada kepandaian",listOf("kepandaian tanpa usaha","malas itu baik","pandai kerana nasib")),
        peribahasa(0,"seperti katak di bawah tempurung","sempit pengetahuan dan pengalaman",listOf("suka bersembunyi","pandai berenang","hidup di kampung")),
        peribahasa(1,"melentur buluh biarlah dari rebungnya","mendidik anak sejak kecil",listOf("menebang buluh","bekerja di ladang","membuat bakul")),
        peribahasa(1,"sikit-sikit lama-lama jadi bukit","usaha kecil yang berterusan membuahkan hasil besar",listOf("bukit itu tinggi","kerja mesti cepat","simpan batu")),
        peribahasa(1,"bagai isi dengan kuku","sangat rapat dan tidak terpisah",listOf("selalu bergaduh","jauh berjauhan","tidak kenal")),
        peribahasa(1,"hendak seribu daya, tak hendak seribu dalih","orang yang mahu berusaha akan mencari jalan",listOf("alasan itu penting","daya itu seribu","jangan berusaha")),
        peribahasa(2,"air yang tenang jangan disangka tiada buaya","orang yang pendiam mungkin berbahaya",listOf("sungai itu dalam","buaya suka air tenang","jangan mandi sungai")),
        peribahasa(2,"bagai menatang minyak yang penuh","menjaga dengan penuh berhati-hati",listOf("membawa minyak","minyak itu tumpah","kerja yang mudah")),
        peribahasa(2,"sesal dahulu pendapatan, sesal kemudian tidak berguna","fikir dahulu sebelum bertindak",listOf("menyesal itu baik","pendapatan itu penting","bertindak tanpa fikir")),
        peribahasa(2,"di mana bumi dipijak, di situ langit dijunjung","menghormati adat tempat yang didiami",listOf("berjalan di bumi","melihat langit","pindah randah")),
        peribahasa(3,"bagai enau dalam belukar, melepaskan pucuk masing-masing","pentingkan diri sendiri tanpa mempedulikan orang lain",listOf("bekerjasama erat","hidup di hutan","menanam pokok")),
        peribahasa(3,"tak lapuk dek hujan, tak lekang dek panas","adat atau kebenaran yang kekal tidak berubah",listOf("benda yang rosak","cuaca yang berubah","pakaian yang lama")),
        peribahasa(3,"bagai anjing dengan kucing","selalu bertengkar dan tidak sefahaman",listOf("sangat mesra","haiwan peliharaan","bermain bersama")),
        peribahasa(3,"kalah jadi abu, menang jadi arang","kedua-dua pihak rugi dalam pertengkaran",listOf("api yang marak","menang itu untung","abu itu ringan")),

        // Tatabahasa
        tatabahasa(0,"Pilih ayat yang betul.","Ali membaca buku di perpustakaan.",listOf("Ali buku membaca di perpustakaan.","Membaca Ali buku perpustakaan di.","Buku Ali di membaca perpustakaan."),"Susunan ayat yang betul ialah subjek + kata kerja + objek + keterangan."),
        tatabahasa(0,"\"_____ pergi ke sekolah.\" Kata ganti nama yang sesuai ialah","Saya",listOf("Mereka","Dia","Kamu semua"),"\"Saya\" sesuai untuk penutur sendiri."),
        tatabahasa(0,"Kata kerja dalam ayat \"Ibu memasak nasi.\" ialah","memasak",listOf("Ibu","nasi","di dapur"),"\"Memasak\" ialah perbuatan."),
        tatabahasa(0,"\"Aisyah _____ Wei Ming belajar bersama.\" Kata hubung yang betul ialah","dan",listOf("tetapi","kerana","atau"),"\"Dan\" menghubungkan dua subjek."),
        tatabahasa(0,"Imbuhan yang betul: \"Adik _____main bola di padang.\"","ber",listOf("me","ter","di"),"\"Bermain\" ialah kata kerja yang betul."),
        tatabahasa(1,"Pilih ayat yang menggunakan kata sendi yang betul.","Buku itu terletak di atas meja.",listOf("Buku itu terletak pada atas meja.","Buku itu terletak dari atas meja.","Buku itu terletak ke atas meja."),"\"Di atas\" menunjukkan tempat."),
        tatabahasa(1,"\"Pelajar itu rajin, _____ dia berjaya.\" Kata hubung yang sesuai ialah","oleh itu",listOf("tetapi","walaupun","sambil"),"\"Oleh itu\" menunjukkan akibat."),
        tatabahasa(1,"Kata adjektif dalam ayat \"Bunga itu sangat harum.\" ialah","harum",listOf("bunga","itu","sangat"),"\"Harum\" menerangkan sifat bunga."),
        tatabahasa(1,"Imbuhan yang betul: \"Guru _____ajar kami Bahasa Melayu.\"","meng",listOf("ber","ter","pe"),"\"Mengajar\" ialah bentuk yang betul."),
        tatabahasa(1,"Ayat pasif yang betul bagi \"Ali membaca buku itu.\" ialah","Buku itu dibaca oleh Ali.",listOf("Buku itu membaca Ali.","Ali dibaca buku itu.","Buku itu oleh Ali membaca."),"Ayat pasif: objek + di- + kata kerja + oleh + subjek."),
        tatabahasa(2,"Pilih ayat yang betul dari segi tatabahasa.","Para pelajar sedang mengulang kaji pelajaran.",listOf("Para pelajar-pelajar sedang mengulang kaji pelajaran.","Pelajar-pelajar sedang mengulangkaji pelajaran-pelajaran.","Para pelajar sedang mengulang kaji pelajaran-pelajaran."),"\"Para\" tidak digandakan dengan kata ganda."),
        tatabahasa(2,"\"Walaupun hujan lebat, _____ perlawanan diteruskan.\" Kata yang sesuai ialah","namun",listOf("kerana","supaya","agar"),"\"Walaupun... namun\" menunjukkan pertentangan."),
        tatabahasa(2,"Kata nama abstrak dalam senarai berikut ialah","kejujuran",listOf("meja","buku","sekolah"),"Kejujuran tidak dapat dilihat atau disentuh."),
        tatabahasa(2,"Imbuhan yang betul: \"Ke_____an murid itu membanggakan sekolah.\"","jaya",listOf("raji","panda","bera"),"\"Kejayaan\" ialah kata nama terbitan yang betul."),
        tatabahasa(2,"Ayat yang menggunakan kata majmuk yang betul ialah","Dia berterima kasih kepada gurunya.",listOf("Dia terima berterima kasih gurunya.","Dia berterimakasih kepada gurunya.","Dia kasih berterima kepada gurunya."),"\"Berterima kasih\" dieja terpisah."),
        tatabahasa(3,"Pilih ayat yang paling tepat.","Mesyuarat itu ditangguhkan kerana ketiadaan korum.",listOf("Mesyuarat itu ditangguhkan sebab ketiadaan korum.","Mesyuarat itu ditangguh kerana korum tiada.","Mesyuarat itu ditangguhkan oleh kerana ketiadaan korum."),"\"Kerana\" ialah kata hubung yang tepat dalam ayat formal."),
        tatabahasa(3,"Kata kerja transitif dalam ayat berikut ialah","menulis (dalam: Dia menulis surat.)",listOf("berlari (dalam: Dia berlari.)","tidur (dalam: Dia tidur.)","duduk (dalam: Dia duduk.)"),"Kata kerja transitif memerlukan objek."),
        tatabahasa(3,"Ayat songsang yang betul ialah","Cantik sungguh pemandangan itu.",listOf("Pemandangan cantik itu sungguh.","Sungguh pemandangan cantik itu.","Itu pemandangan sungguh cantik."),"Ayat songsang mendahulukan predikat."),
        tatabahasa(3,"Penggunaan kata sendi yang betul ialah","berdasarkan kepada bukti",listOf("berdasarkan pada bukti","berdasarkan dari bukti","berdasarkan dengan bukti"),"\"Berdasarkan kepada\" ialah gabungan yang betul."),
        tatabahasa(3,"Kata bilangan yang betul ialah","beberapa orang pelajar",listOf("beberapa pelajar-pelajar","beberapa orang pelajar-pelajar","beberapa para pelajar"),"\"Beberapa\" tidak diikuti kata ganda atau \"para\".")
    )

    private data class Passage(val tier: Int, val text: String, val qs: List<Triple<String, String, List<String>>>)
    private val passages = listOf(
        Passage(0, "Aisyah bangun awal pagi. Dia menyiram pokok bunga di halaman rumah. Kemudian, dia bersarapan bersama ibu sebelum pergi ke sekolah.",
            listOf(Triple("Apakah yang dilakukan oleh Aisyah pada awal pagi?","Menyiram pokok bunga",listOf("Bermain bola","Membaca buku","Pergi ke pasar")),
                   Triple("Dengan siapakah Aisyah bersarapan?","Ibunya",listOf("Ayahnya","Kakaknya","Kawannya")))),
        Passage(1, "Perpustakaan sekolah dibuka setiap hari persekolahan. Murid-murid boleh meminjam dua buah buku selama seminggu. Wei Ming gemar membaca buku cerita pengembaraan, manakala Priya memilih buku sains.",
            listOf(Triple("Berapa buah buku boleh dipinjam oleh murid?","Dua buah",listOf("Sebuah","Tiga buah","Empat buah")),
                   Triple("Apakah buku kegemaran Priya?","Buku sains",listOf("Buku cerita","Buku komik","Buku lagu")))),
        Passage(2, "Kampung nelayan itu berubah selepas jambatan baharu dibina. Hasil tangkapan kini dapat dihantar ke bandar dengan lebih cepat, dan pendapatan penduduk meningkat. Namun, mereka tetap menjaga kebersihan pantai kerana sedar rezeki mereka bergantung pada laut.",
            listOf(Triple("Apakah kesan pembinaan jambatan baharu?","Hasil tangkapan dihantar lebih cepat dan pendapatan meningkat",listOf("Penduduk berpindah","Pantai menjadi kotor","Nelayan berhenti melaut")),
                   Triple("Mengapakah penduduk menjaga kebersihan pantai?","Rezeki mereka bergantung pada laut",listOf("Arahan pelancong","Pantai itu sempit","Mereka suka berenang")))),
        Passage(3, "Kecerdasan buatan mengubah cara manusia bekerja, namun ia tidak menggantikan pertimbangan manusia. Mesin boleh memproses data dengan pantas, tetapi keputusan yang melibatkan nilai dan empati masih memerlukan manusia. Oleh itu, kemahiran berfikir secara kritis semakin penting.",
            listOf(Triple("Apakah hujah utama petikan ini?","AI membantu tetapi tidak menggantikan pertimbangan manusia",listOf("AI patut menggantikan semua pekerja","Manusia tidak perlu berfikir","Data tidak penting")),
                   Triple("Kemahiran apakah yang semakin penting menurut petikan?","Berfikir secara kritis",listOf("Menaip dengan pantas","Menghafal data","Bekerja sendirian"))))
    )

    fun generate(level: String, topic: String, seed: Long, mcqCount: Int = 20): Paper {
        val tier = (levels.indexOf(level).coerceAtLeast(0)) / 2
        val rnd = Random(seed)
        var pool = bank.filter { it.tier <= tier && (topic == topics[0] || it.topic == topic) }
        if (pool.size < mcqCount) pool = bank.filter { topic == topics[0] || it.topic == topic }
        if (pool.size < mcqCount) pool = bank
        val chosen = pool.shuffled(rnd).take(mcqCount)
        val mcqs = chosen.map { item ->
            val options = (listOf(item.answer) + item.distractors).shuffled(rnd)
            Mcq(item.q, options, options.indexOf(item.answer), item.why)
        }.toMutableList()
        if (topic == topics[0] || topic == "Pemahaman") {
            val p = passages.filter { it.tier <= tier }.lastOrNull() ?: passages.first()
            val pqs = p.qs.map { (q, a, d) ->
                val options = (listOf(a) + d).shuffled(rnd)
                Mcq("Berdasarkan petikan berikut: \"${p.text}\" — $q", options, options.indexOf(a), "Jawapan terdapat dalam petikan.")
            }
            val replace = minOf(pqs.size, mcqs.size)
            for (i in 0 until replace) mcqs[mcqs.size - 1 - i] = pqs[i]
        }
        val structured = when (topic) {
            "Peribahasa" -> listOf(
                "Tulis satu ayat menggunakan peribahasa \"bagai aur dengan tebing\"." to "Contoh: Penduduk kampung bagai aur dengan tebing apabila bergotong-royong membersihkan surau.",
                "Terangkan maksud peribahasa \"melentur buluh biarlah dari rebungnya\"." to "Mendidik dan membentuk akhlak anak sejak kecil lagi.",
                "Berikan satu peribahasa yang bermaksud usaha yang berterusan membuahkan hasil." to "Sikit-sikit lama-lama jadi bukit.",
                "Tulis peribahasa yang sesuai bagi orang yang sangat rapat." to "Bagai isi dengan kuku.",
                "Mengapakah peribahasa penting dalam karangan?" to "Peribahasa mengindahkan bahasa dan menunjukkan penguasaan kosa kata.")
            "Pemahaman" -> listOf(
                "Tulis ringkasan petikan dalam tidak lebih daripada 40 patah perkataan." to "Ringkasan mesti merangkumi isi utama petikan dengan ayat sendiri.",
                "Apakah pengajaran yang dapat diambil daripada petikan?" to "Pengajaran mestilah berkaitan dengan isi petikan dan dinyatakan dengan jelas.",
                "Berikan maksud perkataan yang digariskan dalam petikan." to "Maksud mengikut konteks ayat dalam petikan.",
                "Pada pendapat anda, apakah tindakan seterusnya watak utama?" to "Jawapan munasabah yang disokong oleh isi petikan.",
                "Tulis satu ayat soalan berdasarkan petikan." to "Ayat soalan yang jawapannya terdapat dalam petikan.")
            "Karangan" -> listOf(
                "Tulis perenggan pembuka karangan bertajuk \"Hari yang Tidak Dapat Kulupakan\"." to "Pembuka yang menarik dengan latar masa, tempat dan perasaan.",
                "Senaraikan tiga isi untuk karangan tentang kepentingan membaca." to "Menambah ilmu, meluaskan kosa kata, mengisi masa lapang dengan berfaedah.",
                "Tulis ayat penutup karangan tentang amalan berjimat cermat." to "Penutup yang merumuskan isi dan menyatakan harapan.",
                "Tulis dua ayat menggunakan penanda wacana \"selain itu\" dan \"kesimpulannya\"." to "Ayat yang menggunakan penanda wacana dengan betul.",
                "Tulis dialog ringkas antara murid dan guru tentang kerja rumah." to "Dialog dengan tanda petik dan tanda baca yang betul.")
            else -> listOf(
                "Bina ayat menggunakan perkataan \"tekun\"." to "Contoh: Aisyah tekun mengulang kaji pelajaran setiap malam.",
                "Tulis sinonim dan antonim bagi perkataan \"berani\"." to "Sinonim: gagah. Antonim: penakut.",
                "Betulkan ayat berikut: \"Para pelajar-pelajar sedang belajar.\"" to "Para pelajar sedang belajar.",
                "Tulis satu ayat majmuk menggunakan kata hubung \"kerana\"." to "Contoh: Dia gembira kerana berjaya dalam peperiksaan.",
                "Terangkan maksud peribahasa \"rajin pangkal pandai\"." to "Kerajinan membawa kepada kepandaian.")
        }
        return Paper("Kertas Latihan Bahasa Melayu — Mahir Kertas", level, topic, mcqs, structured)
    }
}
