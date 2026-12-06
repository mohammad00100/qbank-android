package shop.jokerx.qbank

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import shop.jokerx.qbank.core.theme.ThemePrefs
import shop.jokerx.qbank.core.worker.FeedSyncWorker
import javax.inject.Inject

@HiltAndroidApp
class QbankApplication : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // Enforce English as the default primary language unless user selects Arabic
        ThemePrefs.init(this)
        FeedSyncWorker.schedule(this)
    }
}
