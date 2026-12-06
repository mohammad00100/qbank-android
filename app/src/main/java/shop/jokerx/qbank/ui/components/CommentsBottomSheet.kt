package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import shop.jokerx.qbank.core.storage.DraftStore
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import shop.jokerx.qbank.R
import shop.jokerx.qbank.data.remote.dto.CommentDto
import shop.jokerx.qbank.ui.theme.QbankCobalt
import shop.jokerx.qbank.ui.viewmodel.CommentsSheetState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    state: CommentsSheetState,
    currentUserId: String?,
    likedCommentIds: Set<String>,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onReplyTo: (CommentDto?) -> Unit,
    onToggleLikeComment: (String) -> Unit,
    onHideOwnComment: (String) -> Unit,
    onSubmit: (String) -> Unit
) {
    val activePost = state.activePost ?: return
    val ctx = LocalContext.current
    var draft by remember(activePost.id) { mutableStateOf(DraftStore.loadCommentDraft(ctx, activePost.id)) }

    // Zero-server-load @mention autocomplete sourced from participants in the current thread
    val activeMentionQuery = remember(draft) {
        val lastAt = draft.lastIndexOf('@')
        if (lastAt >= 0 && (lastAt == 0 || draft[lastAt - 1].isWhitespace())) {
            val tail = draft.substring(lastAt + 1)
            if (tail.none { it.isWhitespace() }) tail else null
        } else null
    }
    val mentionCandidates = remember(state.items, activeMentionQuery) {
        if (activeMentionQuery == null) emptyList()
        else state.items
            .mapNotNull { it.author }
            .distinctBy { it.id }
            .filter { author ->
                val handle = (author.username ?: author.name).lowercase()
                activeMentionQuery.isEmpty() || handle.contains(activeMentionQuery.lowercase()) || author.name.lowercase().contains(activeMentionQuery.lowercase())
            }
            .take(6)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.84f).imePadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.comments_title), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.items.isEmpty() && !state.isLoading) {
                    item { Text(state.error ?: stringResource(R.string.empty_comments), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(state.items, key = { it.id }) { comment ->
                    val isReply = !comment.parentId.isNullOrBlank()
                    val isLiked = likedCommentIds.contains(comment.id)
                    val isOwn = !currentUserId.isNullOrBlank() && comment.author?.id == currentUserId
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = if (isReply) 28.dp else 0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                val avatar = comment.author?.avatarUrl
                                if (!avatar.isNullOrBlank()) {
                                    AsyncImage(avatar, comment.author.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Text((comment.author?.name ?: "?").take(1).uppercase(), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(comment.author?.name ?: "Member", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    if (comment.author?.verified == true) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.Filled.CheckCircle, null, tint = QbankCobalt, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Text(comment.createdAt.take(10), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isOwn) {
                                IconButton(onClick = { onHideOwnComment(comment.id) }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Filled.Delete, stringResource(R.string.delete_comment), modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(comment.body, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 42.dp))
                        Row(
                            modifier = Modifier.padding(start = 34.dp, top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(onClick = { onToggleLikeComment(comment.id) }) {
                                Icon(
                                    if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    null,
                                    tint = if (isLiked) QbankCobalt else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (isLiked) stringResource(R.string.liked) else stringResource(R.string.like),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            if (!isReply) {
                                TextButton(onClick = { onReplyTo(comment) }) {
                                    Text(stringResource(R.string.reply), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }
                if (!state.nextCursor.isNullOrBlank()) {
                    item {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TextButton(onClick = onLoadMore) { Text(stringResource(R.string.load_more)) }
                        }
                    }
                }
            }

            if (mentionCandidates.isNotEmpty()) {
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                LazyRow(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mentionCandidates, key = { it.id }) { author ->
                        val handle = author.username ?: author.name.replace(" ", "")
                        AssistChip(
                            onClick = {
                                val lastAt = draft.lastIndexOf('@')
                                if (lastAt >= 0) {
                                    draft = draft.substring(0, lastAt) + "@$handle "
                                }
                            },
                            label = { Text("@$handle") }
                        )
                    }
                }
            }

            state.replyTarget?.let { target ->
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)).padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${stringResource(R.string.replying_to)} ${target.author?.name ?: ""}", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = { onReplyTo(null) }, modifier = Modifier.size(28.dp)) { Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp)) }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it; DraftStore.saveCommentDraft(ctx, activePost.id, it) },
                    placeholder = { Text(stringResource(R.string.write_comment_hint)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(999.dp),
                    maxLines = 3
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSubmit(draft)
                            draft = ""
                            DraftStore.clearCommentDraft(ctx, activePost.id)
                        }
                    },
                    enabled = draft.isNotBlank() && !state.isSubmitting
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, stringResource(R.string.send), tint = QbankCobalt)
                }
            }
        }
    }
}
