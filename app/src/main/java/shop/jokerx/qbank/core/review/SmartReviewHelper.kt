package shop.jokerx.qbank.core.review

import android.app.Activity
import android.content.Context
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Polite, non-intrusive Google Play In-App Review helper.
 * Triggers at most once after the user passes an exam with score >= 85%.
 */
object SmartReviewHelper {
    private const val PREF = "qbank_review_prefs"
    private const val KEY_PROMPTED = "play_review_prompted"

    fun maybePromptAfterHighScore(activity: Activity?, passed: Boolean, scorePercent: Double) {
        if (activity == null || !passed || scorePercent < 85.0) return
        val sp = activity.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        if (sp.getBoolean(KEY_PROMPTED, false)) return

        val manager = ReviewManagerFactory.create(activity)
        manager.requestReviewFlow().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                sp.edit().putBoolean(KEY_PROMPTED, true).apply()
                manager.launchReviewFlow(activity, task.result)
            }
        }
    }
}
