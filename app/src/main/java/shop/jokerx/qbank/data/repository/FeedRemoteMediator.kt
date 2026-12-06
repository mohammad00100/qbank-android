package shop.jokerx.qbank.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import shop.jokerx.qbank.data.local.FeedRemoteKeyEntity
import shop.jokerx.qbank.data.local.PostEntity
import shop.jokerx.qbank.data.local.QbankDatabase
import shop.jokerx.qbank.data.remote.QbankV1ApiService

@OptIn(ExperimentalPagingApi::class)
class FeedRemoteMediator(
    private val api: QbankV1ApiService,
    private val db: QbankDatabase
) : RemoteMediator<Int, PostEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, PostEntity>
    ): MediatorResult {
        val cursor: String? = when (loadType) {
            LoadType.REFRESH -> null
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> {
                val lastItem = state.lastItemOrNull()
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                val key = db.remoteKeyDao().remoteKeyByPostId(lastItem.id)
                key?.nextCursor ?: return MediatorResult.Success(endOfPaginationReached = true)
            }
        }

        return try {
            val env = api.getFeed(cursor = cursor)
            if (!env.ok || env.data == null) {
                return MediatorResult.Error(IllegalStateException(env.error?.message ?: "Feed error"))
            }
            val items = env.data.items
            val nextCursor = env.data.pagination?.nextCursor
            val endReached = items.isEmpty() || nextCursor.isNullOrBlank()
            val now = System.currentTimeMillis()

            db.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    db.remoteKeyDao().clearAll()
                    db.postDao().clearAll()
                }
                val offset = if (loadType == LoadType.REFRESH) 0 else db.postDao().countPosts()
                db.postDao().upsertAll(items.mapIndexed { i, dto -> dto.toEntity(offset + i, now) })
                db.remoteKeyDao().insertAll(items.map { FeedRemoteKeyEntity(it.id, nextCursor, now) })
            }
            MediatorResult.Success(endOfPaginationReached = endReached)
        } catch (e: Exception) {
            MediatorResult.Error(e)
        }
    }
}
