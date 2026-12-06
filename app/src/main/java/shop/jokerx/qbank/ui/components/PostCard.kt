package shop.jokerx.qbank.ui.components
import androidx.compose.material.icons.rounded.ThumbUpOffAlt
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import shop.jokerx.qbank.R
import shop.jokerx.qbank.data.local.PostEntity
import shop.jokerx.qbank.ui.theme.QbankCobalt
import shop.jokerx.qbank.ui.theme.UnlimitedAmber
import shop.jokerx.qbank.ui.theme.UnlimitedAmberBg

@Composable
fun PostCard(
    post: PostEntity,
    onAuthorClick: () -> Unit,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    isOwnPost: Boolean = false,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    onImageClick: (String) -> Unit = {},
    onReport: () -> Unit,
    onExpandBody: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember(post.id) { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val likeScale by animateFloatAsState(
        targetValue = if (post.liked) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "likeBounce"
    )
    val isUnlimited = post.authorMembership.equals("unlimited", ignoreCase = true)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).clickable(onClick = onAuthorClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .then(if (isUnlimited) Modifier.border(1.75.dp, UnlimitedAmber, CircleShape).padding(2.dp) else Modifier)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (!post.authorAvatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(post.authorAvatarUrl).crossfade(true).build(),
                            contentDescription = post.authorName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(post.authorName.ifBlank { "Q" }.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = QbankCobalt)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (post.authorVerified) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = stringResource(R.string.verified_member),
                                tint = if (isUnlimited) UnlimitedAmber else QbankCobalt,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (isUnlimited) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.unlimited_tier),
                                color = UnlimitedAmber,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(UnlimitedAmberBg).padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${post.createdAt.take(10)} · ${if (post.type == "article") stringResource(R.string.article_badge) else stringResource(R.string.discussion_badge)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(if (post.saved) R.string.action_saved else R.string.action_save)) },
                        onClick = { menuOpen = false; haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSave() }
                    )
                    if (isOwnPost) {
                        DropdownMenuItem(text = { Text("Edit discussion") }, onClick = { menuOpen = false; onEdit() })
                        DropdownMenuItem(text = { Text("Delete discussion") }, onClick = { menuOpen = false; onDelete() })
                    } else {
                        DropdownMenuItem(text = { Text("Report post") }, onClick = { menuOpen = false; onReport() })
                    }
                }
            }
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            if (post.title.isNotBlank()) {
                Text(post.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, lineHeight = 23.sp))
                Spacer(Modifier.height(5.dp))
            }
            val body = if (expanded && !post.fullBody.isNullOrBlank()) post.fullBody else post.bodyPreview
            if (body.isNotBlank()) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                    maxLines = if (expanded) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis
                )
                if (body.length > 155 || post.bodyTruncated) {
                    Text(
                        text = if (expanded) stringResource(R.string.see_less) else stringResource(R.string.see_more),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp).clickable {
                            if (!expanded) onExpandBody()
                            expanded = !expanded
                        }.padding(vertical = 4.dp)
                    )
                }
            }
        }

        if (!post.imageUrl.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(post.imageUrl).crossfade(true).build(),
                contentDescription = post.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10f).background(MaterialTheme.colorScheme.surfaceVariant).clickable { onImageClick(post.imageUrl) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(18.dp).clip(CircleShape).background(QbankCobalt), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ThumbUp, null, tint = Color.White, modifier = Modifier.size(11.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text(post.likesCount.toString(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = "${post.commentsCount} ${stringResource(R.string.comments_title)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable(onClick = onComment).padding(vertical = 2.dp)
            )
        }

        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)) {
            StreamAction(
                icon = if (post.liked) Icons.Rounded.ThumbUp else Icons.Rounded.ThumbUpOffAlt,
                label = stringResource(if (post.liked) R.string.action_liked else R.string.action_like),
                tint = if (post.liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                iconModifier = Modifier.scale(likeScale),
                onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onLike() },
                modifier = Modifier.weight(1f)
            )
            StreamAction(
                icon = Icons.Rounded.ChatBubbleOutline,
                label = stringResource(R.string.action_comment),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onComment,
                modifier = Modifier.weight(1f)
            )
            StreamAction(
                icon = if (post.saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                label = stringResource(if (post.saved) R.string.action_saved else R.string.action_save),
                tint = if (post.saved) UnlimitedAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSave() },
                modifier = Modifier.weight(1f)
            )
            StreamAction(
                icon = Icons.Rounded.Share,
                label = stringResource(R.string.action_share),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onShare,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StreamAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier
) {
    // Clean icon-only post action button (48dp touch target, screen-reader accessible, zero text label)
    Box(
        modifier = modifier.heightIn(min = 48.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = iconModifier.size(21.dp)
        )
    }
}

@Composable
fun ComposerPromptCard(avatarUrl: String?, displayName: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(model = avatarUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text(displayName.ifBlank { "Q" }.take(1).uppercase(), color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier.weight(1f).heightIn(min = 42.dp).clip(RoundedCornerShape(999.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(stringResource(R.string.composer_prompt), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Filled.Edit, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
    }
}
