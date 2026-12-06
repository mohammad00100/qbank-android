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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    initialName: String,
    initialUsername: String = "",
    licences: List<shop.jokerx.qbank.data.remote.dto.LicenceOptionDto> = emptyList(),
    onLoadLicences: () -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        username: String,
        phone: String,
        bio: String,
        country: String,
        licenceId: Int?,
        isPublic: Boolean,
        showLicence: Boolean,
        showInstitution: Boolean,
        certShowInst: Boolean
    ) -> Unit
) {
    LaunchedEffect(Unit) { if (licences.isEmpty()) onLoadLicences() }
    var name by remember { mutableStateOf(initialName) }
    var username by remember { mutableStateOf(initialUsername) }
    var phone by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var selectedLicenceId by remember { mutableStateOf<Int?>(null) }
    var isPublic by remember { mutableStateOf(true) }
    var showLicence by remember { mutableStateOf(true) }
    var showInstitution by remember { mutableStateOf(true) }
    var certShowInst by remember { mutableStateOf(true) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Edit Profile & Privacy", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, "Close") }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(username, { username = it }, label = { Text("Username (@handle)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bio, { bio = it }, label = { Text("Aviation bio & role") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(country, { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                if (licences.isNotEmpty()) {
                    Text("Aviation Licence / Pathway", style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        licences.take(4).forEach { lic ->
                            FilterChip(
                                selected = selectedLicenceId == lic.id,
                                onClick = { selectedLicenceId = if (selectedLicenceId == lic.id) null else lic.id },
                                label = { Text(lic.code.ifBlank { lic.name }) }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background)

            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Profile Visibility & Credentials", style = MaterialTheme.typography.titleMedium)
                ProfileSwitchRow("Public profile", isPublic) { isPublic = it }
                ProfileSwitchRow("Show aviation licence badge", showLicence) { showLicence = it }
                ProfileSwitchRow("Show academy / institution", showInstitution) { showInstitution = it }
                ProfileSwitchRow("Show institution on certificates", certShowInst) { certShowInst = it }
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(999.dp), modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(
                    onClick = { onSave(name, username, phone, bio, country, selectedLicenceId, isPublic, showLicence, showInstitution, certShowInst) },
                    enabled = name.isNotBlank(),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save Changes")
                }
            }
        }
    }
}

@Composable
private fun ProfileSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
