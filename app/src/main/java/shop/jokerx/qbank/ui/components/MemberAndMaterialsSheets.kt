package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import shop.jokerx.qbank.data.remote.dto.StudyMaterialDto
import shop.jokerx.qbank.ui.theme.EmeraldPass
import shop.jokerx.qbank.ui.theme.QbankCobalt
import shop.jokerx.qbank.ui.viewmodel.MaterialsSheetState
import shop.jokerx.qbank.ui.viewmodel.MemberProfileSheetState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberProfileBottomSheet(
    state: MemberProfileSheetState,
    onDismiss: () -> Unit,
    onToggleFollow: () -> Unit,
    onBlock: () -> Unit,
    onOpenConnections: (String, String, Int) -> Unit = { _, _, _ -> }
) {
    if (!state.isOpen) return
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                val p = state.profile ?: return@ModalBottomSheet
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Box(
                                modifier = Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!p.avatarUrl.isNullOrBlank()) {
                                    AsyncImage(p.avatarUrl, p.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Text(p.name.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, color = QbankCobalt)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.name, style = MaterialTheme.typography.headlineSmall)
                                if (p.verified) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Filled.CheckCircle, null, tint = QbankCobalt, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = "@${p.username} · ${p.followersCount} followers · ${p.followingCount} following",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            p.bio?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(6.dp))
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                                TextButton(onClick = { onOpenConnections(p.id, p.name, 0) }) { Text("Followers") }
                                TextButton(onClick = { onOpenConnections(p.id, p.name, 1) }) { Text("Following") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = onToggleFollow, shape = RoundedCornerShape(999.dp)) {
                                    Text(if (p.following) "Following" else "Follow")
                                }
                                OutlinedButton(onClick = onBlock, shape = RoundedCornerShape(999.dp)) { Text("Block") }
                            }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                    items(state.posts, key = { it.id }) { post ->
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                            if (post.title.isNotBlank()) Text(post.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(post.bodyPreview, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
                        }
                        HorizontalDivider(modifier = Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyMaterialsBottomSheet(
    state: MaterialsSheetState,
    onDismiss: () -> Unit,
    onToggleComplete: (StudyMaterialDto) -> Unit
) {
    if (!state.isOpen) return
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.82f)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(state.moduleName, style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                    if (state.items.isEmpty()) {
                        item { Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) { Text("No study materials found for this module.") } }
                    }
                    items(state.items, key = { it.id }) { mat ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onToggleComplete(mat) }.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(checked = mat.completed, onCheckedChange = { onToggleComplete(mat) })
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(mat.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                mat.summary?.takeIf { it.isNotBlank() }?.let {
                                    Spacer(Modifier.height(4.dp))
                                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (mat.completed) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("Completed", style = MaterialTheme.typography.labelMedium, color = EmeraldPass)
                                }
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}
