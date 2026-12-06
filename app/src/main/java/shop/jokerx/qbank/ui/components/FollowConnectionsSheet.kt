package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import shop.jokerx.qbank.R
import shop.jokerx.qbank.data.remote.dto.PublicUserProfileDto
import shop.jokerx.qbank.ui.theme.QbankCobalt
import shop.jokerx.qbank.ui.viewmodel.FollowConnectionsSheetState

/**
 * Full-Bleed Edge-to-Edge Followers & Following Sheet.
 * Zero floating rounded boxes — rows separated by crisp 0.5dp hairlines.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowConnectionsSheet(
    state: FollowConnectionsSheetState,
    onDismiss: () -> Unit,
    onSwitchTab: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onOpenMember: (String) -> Unit
) {
    if (!state.isOpen) return
    val itemsList = if (state.activeTab == 0) state.followers else state.following
    val hasMore = if (state.activeTab == 0) !state.followersNextCursor.isNullOrBlank() else !state.followingNextCursor.isNullOrBlank()

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.84f)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = state.userName.ifBlank { stringResource(R.string.connections_title) },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }

            TabRow(
                selectedTabIndex = state.activeTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = QbankCobalt
            ) {
                Tab(
                    selected = state.activeTab == 0,
                    onClick = { onSwitchTab(0) },
                    text = { Text(stringResource(R.string.tab_followers)) }
                )
                Tab(
                    selected = state.activeTab == 1,
                    onClick = { onSwitchTab(1) },
                    text = { Text(stringResource(R.string.tab_following)) }
                )
            }

            if (state.isLoading && itemsList.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                    if (itemsList.isEmpty()) {
                        item {
                            Text(
                                text = state.error ?: stringResource(R.string.empty_connections),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    items(itemsList, key = { it.id }) { member ->
                        FollowMemberRow(member = member, onClick = { onOpenMember(member.id) })
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                    if (hasMore) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                TextButton(onClick = onLoadMore) {
                                    Text(stringResource(R.string.load_more))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowMemberRow(member: PublicUserProfileDto, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (!member.avatarUrl.isNullOrBlank()) {
                AsyncImage(member.avatarUrl, member.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text(
                    member.name.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (member.verified) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.CheckCircle, null, tint = QbankCobalt, modifier = Modifier.size(16.dp))
                }
            }
            if (!member.username.isNullOrBlank()) {
                Text(
                    text = "@${member.username}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!member.bio.isNullOrBlank()) {
                Text(
                    text = member.bio.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
