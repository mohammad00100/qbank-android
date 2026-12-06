package shop.jokerx.qbank.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY sortOrder ASC")
    fun pagingSource(): PagingSource<Int, PostEntity>

    @Query("SELECT * FROM posts WHERE saved = 1 ORDER BY sortOrder ASC")
    fun observeSavedPosts(): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(posts: List<PostEntity>)

    @Query("UPDATE posts SET liked = :liked, likesCount = :count WHERE id = :postId")
    suspend fun updateLikeState(postId: String, liked: Boolean, count: Int)

    @Query("UPDATE posts SET saved = :saved WHERE id = :postId")
    suspend fun updateSavedState(postId: String, saved: Boolean)

    @Query("UPDATE posts SET fullBody = :body, bodyTruncated = 0 WHERE id = :postId")
    suspend fun updateFullBody(postId: String, body: String)

    @Query("UPDATE posts SET commentsCount = commentsCount + 1 WHERE id = :postId")
    suspend fun incrementCommentsCount(postId: String)

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun countPosts(): Int

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deleteById(postId: String)

    @Query("DELETE FROM posts")
    suspend fun clearAll()
}

@Dao
interface FeedRemoteKeyDao {
    @Query("SELECT * FROM feed_remote_keys WHERE postId = :postId")
    suspend fun remoteKeyByPostId(postId: String): FeedRemoteKeyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(keys: List<FeedRemoteKeyEntity>)

    @Query("DELETE FROM feed_remote_keys")
    suspend fun clearAll()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<NotificationEntity>)

    @Query("UPDATE notifications SET read = 1")
    suspend fun markAllReadLocal()

    @Query("DELETE FROM notifications")
    suspend fun clearAll()
}
