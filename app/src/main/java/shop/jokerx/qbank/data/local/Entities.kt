package shop.jokerx.qbank.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val bodyPreview: String,
    val fullBody: String?,
    val bodyTruncated: Boolean,
    val slug: String,
    val imageUrl: String?,
    val publicUrl: String,
    val authorId: String,
    val authorName: String,
    val authorAvatarUrl: String?,
    val authorVerified: Boolean,
    val authorMembership: String,
    val likesCount: Int,
    val commentsCount: Int,
    val liked: Boolean,
    val saved: Boolean,
    val createdAt: String,
    val sortOrder: Int,
    val cachedAtMs: Long
)

@Entity(tableName = "feed_remote_keys")
data class FeedRemoteKeyEntity(
    @PrimaryKey val postId: String,
    val nextCursor: String?,
    val updatedAtMs: Long
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val url: String?,
    val read: Boolean,
    val createdAt: String,
    val cachedAtMs: Long
)
