package com.simoesctt.mahirkertas

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var levelSpinner: Spinner
    private lateinit var topicSpinner: Spinner
    private var paper: Paper? = null
    private var showKey = false
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences("mahir", MODE_PRIVATE) }
    private fun today(): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    private fun thisMonth(): String = SimpleDateFormat("yyyyMM", Locale.US).format(Date())
    private fun isPro(): Boolean = ProGate.isProActive(prefs.getString("pro_until", null), thisMonth())
    private fun papersToday(): Int = if (prefs.getString("papers_date", "") == today()) prefs.getInt("papers_count", 0) else 0
    private fun refreshStatus() {
        status.text = if (isPro()) "Pro aktif sehingga akhir bulan ${prefs.getString("pro_until", "")} — semua peringkat, semua topik, tanpa had."
        else "Percuma: Darjah 1-3, Campuran + Perbendaharaan Kata, ${papersToday()}/${ProGate.FREE_PAPERS_PER_DAY} kertas hari ini. Pro US$4.99/sebulan: semua peringkat dan topik, tanpa had."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            setBackgroundColor(Color.rgb(18, 24, 20))
        }
        root.addView(TextView(this).apply {
            text = "Mahir Kertas"
            textSize = 30f
            setTextColor(Color.rgb(240, 200, 90))
        })
        root.addView(TextView(this).apply {
            text = "Penjana kertas latihan Bahasa Melayu — Darjah 1 hingga Menengah 2. Berfungsi sepenuhnya di luar talian."
            textSize = 15f
            setTextColor(Color.WHITE)
        })
        levelSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, PaperGenerator.levels)
            setSelection(2)
        }
        topicSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, PaperGenerator.topics)
        }
        root.addView(label("Peringkat")); root.addView(levelSpinner)
        root.addView(label("Topik")); root.addView(topicSpinner)

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(button("Jana Kertas") { generate() })
        row.addView(button("Skema") {
            showKey = !showKey; render()
        })
        root.addView(row)
        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row2.addView(button("Kongsi") { share() })
        row2.addView(button("Cetak / PDF") { printPaper() })
        root.addView(row2)
        status = TextView(this).apply { textSize = 14f; setTextColor(Color.rgb(240, 200, 90)); setPadding(8, 16, 8, 8) }
        root.addView(status)
        val row3 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row3.addView(button("Naik Taraf Pro US$4.99/bln") {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ProGate.STRIPE_PRO_URL)))
        })
        root.addView(row3)
        val codeInput = EditText(this).apply {
            hint = "Kod buka Pro (dari e-mel selepas bayaran)"
            setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
        }
        val row4 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row4.addView(codeInput, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f))
        row4.addView(button("Buka Pro") {
            val until = ProGate.unlockUntil(codeInput.text.toString(), thisMonth())
            if (until != null) {
                prefs.edit().putString("pro_until", until).apply()
                output.text = "Pro dibuka sehingga akhir bulan $until. Terima kasih!"
            } else {
                output.text = "Kod tidak sah atau telah tamat. Selepas bayaran Stripe, kod dihantar melalui e-mel; sokongan: amexsimoes@gmail.com"
            }
            refreshStatus()
        })
        root.addView(row4)

        output = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(8, 24, 8, 24)
        }
        val scroll = ScrollView(this)
        scroll.addView(output)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
        generate()
    }

    private fun label(s: String) = TextView(this).apply { text = s; setTextColor(Color.rgb(240, 200, 90)); textSize = 15f }
    private fun button(s: String, onClick: () -> Unit) = Button(this).apply {
        text = s
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        setOnClickListener { onClick() }
    }

    private fun generate() {
        val level = levelSpinner.selectedItem as String
        val topic = topicSpinner.selectedItem as String
        val reason = ProGate.blockReason(level, topic, papersToday(), isPro())
        if (reason != null) {
            output.text = reason + "\n\nTekan 'Naik Taraf Pro' untuk melanggan US$4.99/sebulan, kemudian masukkan kod buka yang dihantar melalui e-mel."
            refreshStatus()
            return
        }
        prefs.edit().putString("papers_date", today()).putInt("papers_count", papersToday() + 1).apply()
        paper = PaperGenerator.generate(
            levelSpinner.selectedItem as String,
            topicSpinner.selectedItem as String,
            System.nanoTime()
        )
        showKey = false
        render()
        refreshStatus()
    }

    private fun render() {
        output.text = paper?.toText(showKey) ?: ""
    }

    private fun share() {
        val text = paper?.toText(showKey) ?: return
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Kertas Latihan Bahasa Melayu — Mahir Kertas")
            putExtra(Intent.EXTRA_TEXT, text)
        }, "Kongsi kertas latihan"))
    }

    private fun printPaper() {
        val text = paper?.toText(showKey) ?: return
        val pm = getSystemService(PRINT_SERVICE) as PrintManager
        pm.print("Mahir Kertas — Kertas Latihan", TextPrintAdapter(text), PrintAttributes.Builder().build())
    }

    private class TextPrintAdapter(private val text: String) : PrintDocumentAdapter() {
        private val lines = text.lines().flatMap { wrap(it, 92) }
        private val linesPerPage = 46
        private fun wrap(s: String, width: Int): List<String> {
            if (s.length <= width) return listOf(s)
            val out = mutableListOf<String>(); var rest = s
            while (rest.length > width) {
                var cut = rest.lastIndexOf(' ', width); if (cut <= 0) cut = width
                out.add(rest.substring(0, cut)); rest = "   " + rest.substring(cut).trim()
            }
            out.add(rest); return out
        }
        override fun onLayout(old: PrintAttributes?, new: PrintAttributes, signal: CancellationSignal?,
                              callback: LayoutResultCallback, extras: Bundle?) {
            val pages = maxOf(1, (lines.size + linesPerPage - 1) / linesPerPage)
            callback.onLayoutFinished(
                PrintDocumentInfo.Builder("mahir-kertas.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(pages).build(), true)
        }
        override fun onWrite(pages: Array<PageRange>, dest: ParcelFileDescriptor,
                             signal: CancellationSignal?, callback: WriteResultCallback) {
            val doc = PdfDocument()
            val paint = Paint().apply { textSize = 11f; color = Color.BLACK }
            val pageCount = maxOf(1, (lines.size + linesPerPage - 1) / linesPerPage)
            for (p in 0 until pageCount) {
                val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, p + 1).create())
                var y = 48f
                lines.drop(p * linesPerPage).take(linesPerPage).forEach {
                    page.canvas.drawText(it, 40f, y, paint); y += 16f
                }
                doc.finishPage(page)
            }
            FileOutputStream(dest.fileDescriptor).use { doc.writeTo(it) }
            doc.close()
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        }
    }
}
