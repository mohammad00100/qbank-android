package shop.jokerx.qbank.ui.components

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import shop.jokerx.qbank.R
import shop.jokerx.qbank.data.remote.dto.CertificateDetailDto
import shop.jokerx.qbank.ui.theme.EmeraldPass
import shop.jokerx.qbank.ui.theme.QbankCobalt

/**
 * Full-Bleed Certificate Viewer & Public Verification Tool (GET /certificates/{id} & /certificates/verify).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateViewerSheet(
    isOpen: Boolean,
    certificate: CertificateDetailDto?,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onVerifyCode: (String) -> Unit
) {
    if (!isOpen) return
    val context = LocalContext.current
    var codeInput by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.certificate_verify_title), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it },
                    label = { Text(stringResource(R.string.certificate_code_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onVerifyCode(codeInput) },
                    enabled = codeInput.trim().length >= 4,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.verify_now))
                }
                if (!errorMessage.isNullOrBlank()) {
                    Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }

            certificate?.let { cert ->
                HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background)
                val imgUrl = cert.imageWebpUrl ?: cert.imagePngUrl
                if (!imgUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imgUrl,
                        contentDescription = cert.verificationCode,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
                    )
                }
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (cert.revoked) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (cert.revoked) MaterialTheme.colorScheme.error else EmeraldPass,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (cert.revoked) stringResource(R.string.cert_revoked) else stringResource(R.string.cert_valid),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (cert.revoked) MaterialTheme.colorScheme.error else EmeraldPass,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(cert.verificationCode, style = MaterialTheme.typography.titleMedium, color = QbankCobalt)
                    cert.facts?.holderName?.let { Text(it, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold) }
                    cert.facts?.examName?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                    Text(cert.issuedAt.take(10), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (cert.verificationUrl.startsWith("https://")) {
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, "${cert.verificationCode}\n${cert.verificationUrl}")
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(intent, cert.verificationCode))
                            },
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.share_verification_link))
                        }
                    }
                }
            }
        }
    }
}
