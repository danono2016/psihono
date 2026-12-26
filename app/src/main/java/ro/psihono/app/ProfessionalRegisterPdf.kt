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

    fun write(rows: List<ProfessionalEntry>, output: OutputStream) {
        require(rows.isNotEmpty() && rows.validProfessionalEntries())
        val first = rows.first()
        val kind = first.key.kind
        require(rows.all { it.key == first.key })
        val widths = listOf(104) + kind.columns.map { it.width }
        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10f; color = Color.BLACK }
        val bold = TextPaint(body).apply { typeface = Typeface.DEFAULT_BOLD }
        val rule = Paint().apply { color = Color.GRAY; style = Paint.Style.STROKE; strokeWidth = 0.6f }
        val document = PdfDocument()
        try {
            var pageNumber = 0
            fun startPage() = document.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, ++pageNumber).create())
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
                canvas.drawText("Export de probă · Cartea ${first.key.volume}/${first.key.year} · Deschisă la ${first.openedOn.format(dateFormat)}",
                    MARGIN.toFloat(), 68f, bold)
                canvas.withTranslation(MARGIN.toFloat(), 78f) {
                    layout(first.holder, body, WIDTH - 2 * MARGIN).draw(this)
                }
                drawCells(canvas, widths, header, TABLE_TOP, headerHeight, 0, rule)
                top = TABLE_TOP + headerHeight
            }

            fun finishPage() {
                page.canvas.drawText("Pagina $pageNumber", MARGIN.toFloat(), 566f, body)
                document.finishPage(page)
            }

            drawHeader()
            rows.sortedBy { it.number }.forEach { row ->
                val dateAndNumber = listOfNotNull("Nr. ${row.number}", row.date.format(dateFormat), row.time?.format(timeFormat))
                    .joinToString("\n")
                val values = listOf(dateAndNumber) + row.values.map { it.replace(Regex("\\s+"), " ") }
                val cells = values.mapIndexed { index, value -> layout(value, body, widths[index] - 2 * CELL_PADDING) }
                val height = cells.maxOf { it.height }
                val pageCapacity = TABLE_BOTTOM - TABLE_TOP - headerHeight - 2 * CELL_PADDING
                var offset = 0
                if (height <= pageCapacity && top + height + 2 * CELL_PADDING > TABLE_BOTTOM) {
                    finishPage()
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
                        drawCells(page.canvas, widths, cells, top, fragmentHeight, offset, rule)
                        top += fragmentHeight
                        offset = end
                    }
                    if (offset < height) {
                        finishPage()
                        page = startPage()
                        drawHeader()
                    }
                }
            }
            finishPage()
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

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
