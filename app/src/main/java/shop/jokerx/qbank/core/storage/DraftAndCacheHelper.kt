package shop.jokerx.qbank.core.storage

import android.content.Context
import java.io.File
import java.util.Locale

object DraftStore {
    private const val PREF = "qbank_offline_drafts"
    private const val KEY_POST_TITLE = "draft_post_title"
    private const val KEY_POST_BODY = "draft_post_body"

    fun loadPostTitle(context: Context): String =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_POST_TITLE, "").orEmpty()

    fun loadPostBody(context: Context): String =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_POST_BODY, "").orEmpty()

    fun savePostDraft(context: Context, title: String, body: String) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putString(KEY_POST_TITLE, title)
            .putString(KEY_POST_BODY, body)
            .apply()
    }

    fun clearPostDraft(context: Context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .remove(KEY_POST_TITLE)
            .remove(KEY_POST_BODY)
            .apply()
    }

    fun loadCommentDraft(context: Context, postId: String): String =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("comment_$postId", "").orEmpty()

    fun saveCommentDraft(context: Context, postId: String, text: String) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putString("comment_$postId", text)
            .apply()
    }

    fun clearCommentDraft(context: Context, postId: String) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .remove("comment_$postId")
            .apply()
    }
}

object LocalCacheHelper {
    fun getCacheSizeMb(context: Context): String {
        val bytes = dirSize(context.cacheDir)
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }

    fun clearCache(context: Context): Boolean {
        return runCatching {
            context.cacheDir.listFiles()?.forEach { deleteRecursive(it) }
            true
        }.getOrDefault(false)
    }

    private fun dirSize(file: File?): Long {
        if (file == null || !file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { dirSize(it) } ?: 0L
    }

    private fun deleteRecursive(file: File) {
        if (file.isDirectory) file.listFiles()?.forEach { deleteRecursive(it) }
        file.delete()
    }
}
