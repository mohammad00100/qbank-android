package shop.jokerx.qbank.core.media

import android.content.Context
import android.content.Intent
import android.graphics.*
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a crisp 1080x1080 PNG Exam Score Card locally on the user's phone
 * and launches the native Android share sheet (LinkedIn / WhatsApp / Stories).
 */
object ScoreCardGenerator {
    fun shareScoreCard(context: Context, examName: String, scorePercent: Int, passed: Boolean) {
        val bmp = Bitmap.createBitmap(1080, 1080, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 1080f, 1080f,
                Color.parseColor("#0F172A"),
                Color.parseColor("#1D4ED8"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, 1080f, 1080f, bgPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (passed) Color.parseColor("#34D399") else Color.WHITE
            textSize = 210f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#BFDBFE")
            textSize = 42f
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("QBANK AVIATION", 540f, 170f, subPaint)
        canvas.drawText("$scorePercent%", 540f, 540f, scorePaint)
        canvas.drawText(if (passed) "PASSED" else "COMPLETED", 540f, 640f, titlePaint)
        canvas.drawText(examName.take(34), 540f, 770f, subPaint)
        canvas.drawText("jokerx.shop", 540f, 970f, subPaint)

        val dir = File(context.cacheDir, "score_cards").apply { mkdirs() }
        val file = File(dir, "qbank_score_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
        bmp.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Scored $scorePercent% on $examName via Qbank (jokerx.shop)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Exam Score"))
    }
}
