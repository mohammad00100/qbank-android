package shop.jokerx.qbank.data.repository

import shop.jokerx.qbank.data.local.NotificationEntity
import shop.jokerx.qbank.data.local.PostEntity
import shop.jokerx.qbank.data.remote.dto.NotificationDto
import shop.jokerx.qbank.data.remote.dto.PostDto

fun PostDto.toEntity(sortOrder: Int, nowMs: Long = System.currentTimeMillis()): PostEntity {
    return PostEntity(
        id = id,
        type = type,
        title = title,
        bodyPreview = bodyPreview.ifBlank { body.orEmpty() },
        fullBody = body ?: if (!bodyTruncated) bodyPreview else null,
        bodyTruncated = bodyTruncated,
        slug = slug,
        imageUrl = imageUrl,
        publicUrl = publicUrl,
        authorId = author.id,
        authorName = author.name,
        authorAvatarUrl = author.avatarUrl,
        authorVerified = author.verified,
        authorMembership = author.membership,
        likesCount = likesCount,
        commentsCount = commentsCount,
        liked = liked,
        saved = saved,
        createdAt = createdAt,
        sortOrder = sortOrder,
        cachedAtMs = nowMs
    )
}

fun NotificationDto.toEntity(nowMs: Long = System.currentTimeMillis()): NotificationEntity {
    return NotificationEntity(
        id = idString.ifBlank { "${createdAt}_${title.hashCode()}" },
        title = title,
        body = body,
        url = url,
        read = isRead,
        createdAt = createdAt,
        cachedAtMs = nowMs
    )
}
