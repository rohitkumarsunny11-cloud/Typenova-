package com.example.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.model.TestRecord
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object CertificateGenerator {

    const val MIN_ACCURACY_PERCENT = 90.0
    const val DISCLAIMER_TEXT = "Practice certificate — not an accredited qualification."

    fun isEligible(record: TestRecord): Boolean = record.accuracy >= MIN_ACCURACY_PERCENT

    fun printOrSavePdf(context: Context, username: String, record: TestRecord) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "TypeNova_Certificate_${username.replace(" ", "_")}"

        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdf = PdfDocument()
                try {
                    val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create()
                    val page = pdf.startPage(pageInfo)
                    drawCertificatePage(page.canvas, username, record)
                    pdf.finishPage(page)

                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdf.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (t: Throwable) {
                    callback.onWriteFailed(t.message ?: "Failed to generate certificate PDF")
                } finally {
                    pdf.close()
                }
            }
        }

        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    private fun drawCertificatePage(canvas: Canvas, username: String, record: TestRecord) {
        val bgPaint = Paint().apply { color = Color.parseColor("#070B18") }
        canvas.drawRect(0f, 0f, 842f, 595f, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00F0FF")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(28f, 28f, 814f, 567f), 20f, 20f, borderPaint)

        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A855F7")
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
        }
        canvas.drawRoundRect(RectF(40f, 40f, 802f, 555f), 14f, 14f, innerBorder)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00F0FF")
            textSize = 24f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("TYPENOVA", 421f, 96f, brandPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("PRACTICE ACHIEVEMENT CERTIFICATE", 421f, 152f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 16f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("This certifies that", 421f, 204f, subPaint)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00F0FF")
            textSize = 40f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(username, 421f, 260f, namePaint)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 18f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "completed a verified ${record.mode} (${record.subMode}) evaluation",
            421f,
            306f,
            bodyPaint
        )

        val statPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val formattedAcc = "${record.accuracy.roundToInt()}%"
        canvas.drawText(
            "${record.netWpm} Net WPM   •   $formattedAcc Accuracy   •   ${record.durationSeconds}s",
            421f,
            378f,
            statPaint
        )

        val dateStr = SimpleDateFormat("MMMM dd, yyyy", Locale.US).format(Date(record.timestampMillis))
        canvas.drawText("Issued on $dateStr", 421f, 444f, subPaint)

        val disclaimerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F59E0B")
            textSize = 14f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(DISCLAIMER_TEXT, 421f, 514f, disclaimerPaint)
    }
}
