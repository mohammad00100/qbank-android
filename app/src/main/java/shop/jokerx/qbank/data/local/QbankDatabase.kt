package shop.jokerx.qbank.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        PostEntity::class,
        FeedRemoteKeyEntity::class,
        NotificationEntity::class,
        MistakeEntity::class,
        StudyMaterialEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class QbankDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
    abstract fun remoteKeyDao(): FeedRemoteKeyDao
    abstract fun notificationDao(): NotificationDao
    abstract fun offlineStudyDao(): OfflineStudyDao
}
