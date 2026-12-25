package com.simoesctt.mahirkertas

import android.app.Activity
import android.content.Intent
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
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import java.io.FileOutputStream

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var levelSpinner: Spinner
    private lateinit var topicSpinner: Spinner
    private var paper: Paper? = null
    private var showKey = false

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
            setSelection(5)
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
        paper = PaperGenerator.generate(
            levelSpinner.selectedItem as String,
            topicSpinner.selectedItem as String,
            System.nanoTime()
        )
        showKey = false
        render()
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
