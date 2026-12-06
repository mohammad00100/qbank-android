package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import shop.jokerx.qbank.R
import shop.jokerx.qbank.data.remote.dto.PostDto
import shop.jokerx.qbank.ui.theme.QbankCobalt

/**
 * Full-Bleed Edge-to-Edge Articles Archive Sheet (GET /articles).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticlesArchiveSheet(
    isOpen: Boolean,
    articles: List<PostDto>,
    hasMore: Boolean,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenArticle: (PostDto) -> Unit
) {
    if (!isOpen) return
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.88f)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.articles_archive_title), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                if (articles.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.empty_articles),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                items(articles, key = { it.id }) { art ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { onOpenArticle(art); onDismiss() }
                    ) {
                        if (!art.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = art.imageUrl,
                                contentDescription = art.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(176.dp)
                            )
                        }
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Text(
                                text = art.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = art.bodyPreview.ifBlank { art.body.orEmpty() },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${art.author?.name ?: "Qbank"} · ${art.createdAt.take(10)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = QbankCobalt
                            )
                        }
                    }
                    HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background)
                }
                if (hasMore) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                            TextButton(onClick = onLoadMore) { Text(stringResource(R.string.load_more)) }
                        }
                    }
                }
            }
        }
    }
}
