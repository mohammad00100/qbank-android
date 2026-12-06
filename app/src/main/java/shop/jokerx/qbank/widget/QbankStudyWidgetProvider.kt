package shop.jokerx.qbank.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import shop.jokerx.qbank.MainActivity
import shop.jokerx.qbank.R

/**
 * Lightweight zero-bloat Android Home Screen Widget displaying cached Qbank study progress
 * with a 1-tap shortcut into the app (zero background network polling).
 */
class QbankStudyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREF_WIDGET, Context.MODE_PRIVATE)
        val avg = prefs.getInt("avg_score", 0)
        val pass = prefs.getInt("pass_rate", 0)
        val attempts = prefs.getInt("completed_attempts", 0)

        val launchIntent = Intent(context, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            context, 0, launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        appWidgetIds.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_qbank_study).apply {
                setTextViewText(R.id.widget_stats, "Avg $avg% · Pass $pass% · $attempts Exams")
                setOnClickPendingIntent(R.id.widget_root, pending)
            }
            appWidgetManager.updateAppWidget(id, views)
        }
    }

    companion object {
        private const val PREF_WIDGET = "qbank_widget_cache"

        fun updateSnapshot(context: Context, avgScore: Int, passRate: Int, completed: Int) {
            context.getSharedPreferences(PREF_WIDGET, Context.MODE_PRIVATE).edit()
                .putInt("avg_score", avgScore)
                .putInt("pass_rate", passRate)
                .putInt("completed_attempts", completed)
                .apply()
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, QbankStudyWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                QbankStudyWidgetProvider().onUpdate(context, mgr, ids)
            }
        }
    }
}
