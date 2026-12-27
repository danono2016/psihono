package ro.psihono.app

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
import java.time.LocalDate

internal object ClientFormPdf {
    private const val WIDTH = 595
    private const val HEIGHT = 842
    private const val MARGIN = 46
    private const val TOP = 99
    private const val BOTTOM = 772

    fun write(form: ClientFormDraft, output: OutputStream) {
        require(form.readyToExport())
        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 11f; color = Color.BLACK }
        val bold = TextPaint(body).apply { typeface = Typeface.DEFAULT_BOLD }
        val title = TextPaint(bold).apply { textSize = 16f }
        val document = PdfDocument()
        try {
            var number = 0
            var annex = false
            fun start() = document.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, ++number).create()).also {
                it.canvas.drawText(if (annex) PRIVACY_ANNEX_TITLE else form.kind.title, MARGIN.toFloat(), 51f, title)
                val subtitle = if (annex) "Informare furnizată potrivit art. 13 din GDPR" else "Model de lucru · De verificat înainte de semnare"
                it.canvas.drawText(subtitle, MARGIN.toFloat(), 75f, body)
            }
            var page = start()
            var y = TOP

            fun finish() {
                page.canvas.drawText("Pagina $number", MARGIN.toFloat(), 807f, body)
                document.finishPage(page)
            }

            fun nextPage() {
                finish()
                page = start()
                y = TOP
            }

            fun section(label: String, value: String) {
                if (y + 38 > BOTTOM) nextPage()
                page.canvas.drawText(label, MARGIN.toFloat(), (y + 12).toFloat(), bold)
                y += 18
                val layout = StaticLayout.Builder.obtain(value, 0, value.length, body, WIDTH - 2 * MARGIN)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).build()
                var line = 0
                while (line < layout.lineCount) {
                    if (y + layout.getLineBottom(line) - layout.getLineTop(line) > BOTTOM) nextPage()
                    val startY = layout.getLineTop(line)
                    val lastLine = (line until layout.lineCount).last { y + layout.getLineBottom(it) - startY <= BOTTOM }
                    val height = layout.getLineBottom(lastLine) - startY
                    page.canvas.withClip(MARGIN, y, WIDTH - MARGIN, y + height) {
                        withTranslation(MARGIN.toFloat(), (y - startY).toFloat()) { layout.draw(this) }
                    }
                    y += height + 9
                    line = lastLine + 1
                }
            }

            section("Cabinet și psiholog", form.provider.trim())
            section("Client", form.clientName)
            section("Dată", romanianDate.format(LocalDate.parse(form.date)))
            form.kind.fields.zip(form.values).forEach { (field, value) ->
                if (value.isNotBlank()) section(field.label, value.trim())
            }
            form.kind.fixedClauses.forEach { (label, clause) -> section(label, clause) }
            form.kind.declaration?.let { section("Confirmare", it) }
            when (form.kind) {
                ClientFormKind.RECORDING -> {
                    section("Înregistrare audio", "[ ] Permit înregistrarea.    [ ] Refuz înregistrarea.")
                    section("Transcriere, în condițiile descrise", "[ ] Permit transcrierea.    [ ] Refuz transcrierea.")
                }
                else -> Unit
            }
            if (y + 52 > BOTTOM) nextPage()
            val labelY = (y + 16).toFloat()
            val lineY = (y + 48).toFloat()
            val secondColumn = WIDTH / 2f + 12
            page.canvas.drawText("Semnătura clientului", MARGIN.toFloat(), labelY, bold)
            page.canvas.drawText("Semnătura și parafa psihologului", secondColumn, labelY, bold)
            page.canvas.drawLine(MARGIN.toFloat(), lineY, WIDTH / 2f - 12, lineY, body)
            page.canvas.drawLine(secondColumn, lineY, (WIDTH - MARGIN).toFloat(), lineY, body)
            if (form.kind == ClientFormKind.CONTRACT) {
                annex = true
                nextPage()
                section("Operatorul de date", "Cabinetul identificat în contract. Pentru solicitări poți folosi adresa cabinetului din contract.")
                privacyAnnexSections.forEach { (label, clause) -> section(label, clause) }
            }
            finish()
            document.writeTo(output)
        } finally {
            document.close()
        }
    }
}
