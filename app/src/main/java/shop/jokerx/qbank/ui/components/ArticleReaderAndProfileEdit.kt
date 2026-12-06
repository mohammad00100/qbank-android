package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import shop.jokerx.qbank.data.remote.dto.PostDto

/**
 * Full-Bleed calm Article Reader with reading progress bar and A- / A+ typography controls.
 */
@Composable
fun ArticleReaderScreen(
    article: PostDto?,
    onDismiss: () -> Unit
) {
    if (article == null) return
    val scroll = rememberScrollState()
    var fontSizeSp by remember { mutableFloatStateOf(16.5f) }
    val progress = if (scroll.maxValue > 0) scroll.value.toFloat() / scroll.maxValue.toFloat() else 0f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { fontSizeSp = (fontSizeSp - 1.5f).coerceAtLeast(14f) }) { Text("A-") }
                    TextButton(onClick = { fontSizeSp = (fontSizeSp + 1.5f).coerceAtMost(22f) }) { Text("A+") }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, "Close") }
            }
            LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(3.dp))

            Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(bottom = 40.dp)) {
                if (!article.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = article.imageUrl,
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    )
                }
                Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                    Text(article.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${article.author.name} · ${article.createdAt.take(10)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = article.body ?: article.bodyPreview,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * 1.6f).sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun EditProfileDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var bio by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var showInst by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Display name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bio, { bio = it }, label = { Text("Aviation bio") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(country, { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Show institution on certificates", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(checked = showInst, onCheckedChange = { showInst = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, bio, country, showInst) }, enabled = name.isNotBlank(), shape = RoundedCornerShape(999.dp)) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
