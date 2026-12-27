package ro.psihono.app

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.graphics.withClip
import androidx.core.graphics.withTranslation
import java.io.OutputStream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal object ProfessionalRegisterPdf {
    private const val WIDTH = 842
    private const val HEIGHT = 595
    private const val MARGIN = 32
    private const val TABLE_TOP = 116
    private const val TABLE_BOTTOM = 542
    private const val CELL_PADDING = 6
    private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.uuuu")
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
    private val correctionDateFormat = DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm")

    fun write(rows: List<ProfessionalEntry>, output: OutputStream, format: ProfessionalPdfFormat) {
        require(rows.isNotEmpty() && rows.validProfessionalEntries())
        val first = rows.first()
        val kind = first.key.kind
        require(rows.all { it.key == first.key })
        val widths = listOf(104) + kind.columns.map { it.width }
        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10f; color = Color.BLACK }
        val bold = TextPaint(body).apply { typeface = Typeface.DEFAULT_BOLD }
        val rule = Paint().apply { color = Color.GRAY; style = Paint.Style.STROKE; strokeWidth = 0.6f }
        val printProof = format == ProfessionalPdfFormat.PRINT_PROOF
        val document = PdfDocument()
        try {
            var pageNumber = 0
            fun startPage() = document.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, ++pageNumber).create())
            fun finishPage(page: PdfDocument.Page) {
                val canvas = page.canvas
                canvas.drawText("Pagina $pageNumber", MARGIN.toFloat(), 566f, body)
                if (printProof) {
                    val mark = "Probă pentru tipar"
                    canvas.drawText(mark, WIDTH - MARGIN - body.measureText(mark), 566f, body)
                }
                document.finishPage(page)
            }
            if (printProof) {
                val cover = startPage()
                drawCover(cover.canvas, first, bold, body, rule)
                finishPage(cover)
            }
            var page = startPage()
            var top = TABLE_TOP
            val header = (listOf("Număr și dată") + kind.columns.map { it.label }).mapIndexed { index, label ->
                layout(label, bold, widths[index] - 2 * CELL_PADDING)
            }
            val headerHeight = header.maxOf { it.height } + 2 * CELL_PADDING

            fun drawHeader() {
                val canvas = page.canvas
                val title = TextPaint(bold).apply { textSize = 18f }
                canvas.drawText(kind.title, MARGIN.toFloat(), 48f, title)
                val bookLine = "Cartea ${first.key.volume}/${first.key.year}  /  Deschisă la ${first.openedOn.format(dateFormat)}"
                canvas.drawText(if (printProof) bookLine else "Export de probă  /  $bookLine",
                    MARGIN.toFloat(), 68f, bold)
                canvas.withTranslation(MARGIN.toFloat(), 78f) {
                    layout(first.holder, body, WIDTH - 2 * MARGIN).draw(this)
                }
                drawCells(canvas, widths, header, TABLE_TOP, headerHeight, 0, rule)
                top = TABLE_TOP + headerHeight
            }

            drawHeader()
            fun writeRow(values: List<String>, cellWidths: List<Int>, minimumRowHeight: Int = 0) {
                val cells = values.mapIndexed { index, value -> layout(value, body, cellWidths[index] - 2 * CELL_PADDING) }
                val height = maxOf(cells.maxOf { it.height }, minimumRowHeight - 2 * CELL_PADDING)
                val pageCapacity = TABLE_BOTTOM - TABLE_TOP - headerHeight - 2 * CELL_PADDING
                var offset = 0
                if (height <= pageCapacity && top + height + 2 * CELL_PADDING > TABLE_BOTTOM) {
                    finishPage(page)
                    page = startPage()
                    drawHeader()
                }
                while (offset < height) {
                    val available = TABLE_BOTTOM - top - 2 * CELL_PADDING
                    val limit = offset + available
                    val end = if (height <= limit) height else cells
                        .filter { it.height > offset }
                        .minOf { cell ->
                            if (cell.height <= limit) limit else cell.getLineTop(cell.getLineForVertical(limit))
                        }
                    if (end > offset) {
                        val fragmentHeight = end - offset + 2 * CELL_PADDING
                        drawCells(page.canvas, cellWidths, cells, top, fragmentHeight, offset, rule)
                        top += fragmentHeight
                        offset = end
                    }
                    if (offset < height) {
                        finishPage(page)
                        page = startPage()
                        drawHeader()
                    }
                }
            }
            fun writeDetails(label: String, details: ProfessionalDetails) {
                val registration = listOfNotNull(label, details.date.format(dateFormat), details.time?.format(timeFormat))
                    .joinToString("\n")
                writeRow(listOf(registration) + details.values.map(::compact), widths,
                    minimumRowHeight = if (printProof && kind == ProfessionalRegisterKind.ACTS) 42 else 0)
            }
            rows.sortedBy { it.number }.forEach { row ->
                val number = "Nr. ${row.number}"
                writeDetails(if (row.corrections.isEmpty()) number else "$number\nInițială", row.original)
                row.corrections.forEachIndexed { index, correction ->
                    val date = Instant.ofEpochMilli(correction.recordedAt).atZone(ZoneId.systemDefault()).format(correctionDateFormat)
                    val label = "Rectificarea ${index + 1} · poziția ${row.number}"
                    writeRow(listOf("$label · $date · Motiv: ${compact(correction.reason)}"), listOf(widths.sum()))
                    writeDetails("$number\nRectificarea ${index + 1}", correction.details)
                }
            }
            finishPage(page)
            if (printProof) {
                val certification = startPage()
                drawCertification(certification.canvas, first.key, pageNumber, rows.size, bold, body, rule)
                finishPage(certification)
            }
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

    private fun drawCover(canvas: Canvas, entry: ProfessionalEntry, bold: TextPaint, body: TextPaint, rule: Paint) {
        val large = TextPaint(bold).apply { textSize = 32f }
        val title = TextPaint(bold).apply { textSize = 22f }
        val label = TextPaint(bold).apply { textSize = 12f }
        val metadata = TextPaint(body).apply { textSize = 15f }
        canvas.drawText("Probă pentru tipar", 56f, 65f, label)
        canvas.drawText("Registrul profesional", 56f, 156f, large)
        canvas.drawText(entry.key.kind.title, 56f, 196f, title)
        canvas.drawLine(56f, 221f, WIDTH - 56f, 221f, rule)
        canvas.drawText("Cartea nr. ${entry.key.volume} / ${entry.key.year}", 56f, 270f, metadata)
        canvas.drawText("Data deschiderii  ${entry.openedOn.format(dateFormat)}", 56f, 303f, metadata)
        canvas.drawText(entry.key.kind.holderLabel, 56f, 368f, label)
        canvas.withTranslation(56f, 384f) {
            layout(entry.holder, metadata, WIDTH - 112).draw(this)
        }
    }

    private fun drawCertification(canvas: Canvas, key: ProfessionalBookKey, pageCount: Int, entries: Int,
                                  bold: TextPaint, body: TextPaint, rule: Paint) {
        val heading = TextPaint(bold).apply { textSize = 24f }
        val form = TextPaint(body).apply { textSize = 13f }
        canvas.drawText("Filă de certificare", 56f, 80f, heading)
        canvas.drawText("${key.kind.title}  /  Cartea nr. ${key.volume} / ${key.year}", 56f, 118f, form)
        canvas.drawText("Pagini în PDF: $pageCount  /  Poziții înregistrate: $entries", 56f, 152f, form)
        canvas.drawLine(56f, 177f, WIDTH - 56f, 177f, rule)
        canvas.drawText("Rubrici de completat după tipărire și legare", 56f, 214f, form)
        canvas.drawText("Numărul de pagini ale cărții legate", 56f, 263f, form)
        canvas.drawLine(315f, 265f, 490f, 265f, rule)
        canvas.drawText("Data numerotării", 56f, 315f, form)
        canvas.drawLine(315f, 317f, 490f, 317f, rule)
        canvas.drawRect(56f, 375f, 402f, 503f, rule)
        canvas.drawRect(426f, 375f, WIDTH - 56f, 503f, rule)
        canvas.drawText("Semnătura", 70f, 399f, form)
        canvas.drawText("Parafă / ștampilă", 440f, 399f, form)
    }

    private fun compact(text: String) = text.replace(Regex("\\s+"), " ")

    private fun layout(text: String, paint: TextPaint, width: Int): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, width).setIncludePad(false)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

    private fun drawCells(canvas: Canvas, widths: List<Int>, cells: List<StaticLayout>, top: Int, height: Int, offset: Int, rule: Paint) {
        var left = MARGIN
        cells.forEachIndexed { index, cell ->
            val right = left + widths[index]
            canvas.drawRect(left.toFloat(), top.toFloat(), right.toFloat(), (top + height).toFloat(), rule)
            canvas.withClip(left + CELL_PADDING, top + CELL_PADDING, right - CELL_PADDING, top + height - CELL_PADDING) {
                withTranslation((left + CELL_PADDING).toFloat(), (top + CELL_PADDING - offset).toFloat()) {
                    cell.draw(this)
                }
            }
            left = right
        }
    }
}
