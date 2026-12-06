package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import shop.jokerx.qbank.data.remote.dto.*
import shop.jokerx.qbank.ui.theme.QbankCobalt

/**
 * Full Auth Dialog supporting Sign In, Register (with live /licences picker), and Forgot Password.
 */
@Composable
fun UnifiedAuthDialog(
    licences: List<LicenceOptionDto>,
    onLoadLicences: () -> Unit,
    onDismiss: () -> Unit,
    onSignIn: (String, String, String?) -> Unit,
    onRegister: (String, String, String, Int) -> Unit,
    onForgotPassword: (String) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0=SignIn, 1=Register, 2=Reset
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var selectedLicenceId by remember(licences) { mutableIntStateOf(licences.firstOrNull()?.id ?: 1) }

    LaunchedEffect(mode) { if (mode == 1) onLoadLicences() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Sign in", color = if (mode == 0) QbankCobalt else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { mode = 0 })
                Text("Register", color = if (mode == 1) QbankCobalt else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { mode = 1 })
                Text("Reset", color = if (mode == 2) QbankCobalt else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { mode = 2 })
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (mode == 1) {
                    OutlinedTextField(name, { name = it }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (mode != 2) {
                    OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                if (mode == 0) {
                    OutlinedTextField(otp, { otp = it }, label = { Text("2FA Code (if enabled)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                if (mode == 1 && licences.isNotEmpty()) {
                    Text("Aviation Licence:", style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        licences.take(4).forEach { lic ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { selectedLicenceId = lic.id }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedLicenceId == lic.id, onClick = { selectedLicenceId = lic.id })
                                Spacer(Modifier.width(6.dp))
                                Text("${lic.code} · ${lic.name}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            when (mode) {
                0 -> Button(onClick = { onSignIn(email, password, otp) }, enabled = email.isNotBlank() && password.isNotBlank()) { Text("Sign in") }
                1 -> Button(onClick = { onRegister(name, email, password, selectedLicenceId) }, enabled = name.isNotBlank() && email.isNotBlank() && password.length >= 8) { Text("Create Account") }
                else -> Button(onClick = { onForgotPassword(email); onDismiss() }, enabled = email.isNotBlank()) { Text("Send Reset Link") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/**
 * Full-Bleed Modal Sheet for Community Decisions & Appeals + Plans/Allowance + 2FA & Privacy Data Requests.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountComplianceSheet(
    isOpen: Boolean,
    allowance: AttemptAllowanceDto?,
    subscription: SubscriptionInfoDto?,
    plans: List<BillingPlanDto>,
    decisions: List<ModerationDecisionDto>,
    dataRequests: List<DataRequestItemDto>,
    mfaSecret: String?,
    onDismiss: () -> Unit,
    onStartMfa: (String) -> Unit,
    onConfirmMfa: (String) -> Unit,
    onRequestData: (String) -> Unit,
    onUpgradePlan: (String) -> Unit = {},
    onUpgradeCrypto: (String) -> Unit = {},
    onOpenBillingPortal: () -> Unit = {},
    onCancelSubscription: () -> Unit = {},
    onResumeSubscription: () -> Unit = {},
    onRequestEmailVerify: () -> Unit = {},
    onConfirmEmailVerify: (String) -> Unit = {},
    onDownloadExport: (String) -> Unit = {},
    onAppeal: (String, String) -> Unit
) {
    if (!isOpen) return
    var mfaPass by remember { mutableStateOf("") }
    var mfaCode by remember { mutableStateOf("") }
    var emailToken by remember { mutableStateOf("") }
    var appealTarget by remember { mutableStateOf<ModerationDecisionDto?>(null) }
    var appealMsg by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.88f)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Plan, 2FA, Decisions & Privacy", style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                // 1. Subscription & Attempt Allowance
                item {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Subscription & Exam Allowance", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Plan: ${subscription?.plan ?: "free"} (${subscription?.status ?: "active"})",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        allowance?.let { a ->
                            Text(
                                text = if (a.unlimited) "Attempts: Unlimited" else "Used ${a.used} · Remaining ${a.remaining ?: 0}",
                                style = MaterialTheme.typography.labelLarge,
                                color = QbankCobalt
                            )
                        }
                        plans.take(3).forEach { p ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${p.name} ${p.priceDisplay ?: ""}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { onUpgradePlan(p.id) }) { Text("Card") }
                                    TextButton(onClick = { onUpgradeCrypto(p.id) }) { Text("Crypto") }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onOpenBillingPortal, shape = RoundedCornerShape(999.dp)) { Text("Billing Portal") }
                            if (subscription?.status.equals("canceled", true)) {
                                OutlinedButton(onClick = onResumeSubscription, shape = RoundedCornerShape(999.dp)) { Text("Resume") }
                            } else if (subscription?.status.equals("active", true)) {
                                TextButton(onClick = onCancelSubscription) { Text("Cancel Plan", color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                }

                // 2. Two-Factor Authentication (2FA)
                item {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Two-Factor Authentication (2FA)", style = MaterialTheme.typography.titleMedium)
                        if (mfaSecret.isNullOrBlank()) {
                            OutlinedTextField(mfaPass, { mfaPass = it }, label = { Text("Confirm password to setup 2FA") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(onClick = { onStartMfa(mfaPass); mfaPass = "" }, enabled = mfaPass.isNotBlank(), shape = RoundedCornerShape(999.dp)) { Text("Generate 2FA Secret") }
                        } else {
                            Text("Authenticator Secret: $mfaSecret", style = MaterialTheme.typography.labelLarge, color = QbankCobalt)
                            OutlinedTextField(mfaCode, { mfaCode = it }, label = { Text("Enter 6-digit app code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(onClick = { onConfirmMfa(mfaCode); mfaCode = "" }, enabled = mfaCode.length >= 6, shape = RoundedCornerShape(999.dp)) { Text("Enable 2FA") }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                }

                // 2b. Email Verification (POST /security/email/request & /confirm)
                item {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Email Verification", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = onRequestEmailVerify, shape = RoundedCornerShape(999.dp)) {
                            Text("Send Verification Email")
                        }
                        OutlinedTextField(emailToken, { emailToken = it }, label = { Text("Paste email verification token") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(onClick = { onConfirmEmailVerify(emailToken); emailToken = "" }, enabled = emailToken.isNotBlank(), shape = RoundedCornerShape(999.dp)) {
                            Text("Confirm Email")
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                }

                // 3. Community Decisions & Appeals
                item {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Community Decisions (${decisions.size})", style = MaterialTheme.typography.titleMedium)
                        if (decisions.isEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Account in good standing — zero moderation restrictions.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                items(decisions, key = { it.id }) { d ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${d.action} · ${d.status}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(d.reason, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (d.canAppeal) {
                            TextButton(onClick = { appealTarget = d }) { Text("Appeal") }
                        }
                    }
                }

                // 4. Play Store Privacy: Export Data & Delayed Account Deletion
                item {
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Privacy & Data Control", style = MaterialTheme.typography.titleMedium)
                        dataRequests.take(3).forEach { r ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("· ${r.type} (${r.status}) — ${r.createdAt.take(10)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                if (r.type.equals("export", true)) {
                                    TextButton(onClick = { onDownloadExport(r.id) }) { Text("Download JSON") }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { onRequestData("export") }, shape = RoundedCornerShape(999.dp)) { Text("Export My Data") }
                            OutlinedButton(onClick = { onRequestData("delete") }, shape = RoundedCornerShape(999.dp)) { Text("Delete Account") }
                        }
                    }
                }
            }
        }
    }

    appealTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { appealTarget = null },
            title = { Text("Appeal Community Decision") },
            text = { OutlinedTextField(appealMsg, { appealMsg = it }, label = { Text("Explain why this decision should be reviewed…") }, minLines = 3, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                Button(onClick = { onAppeal(target.id, appealMsg); appealMsg = ""; appealTarget = null }, enabled = appealMsg.isNotBlank()) { Text("Submit Appeal") }
            },
            dismissButton = { TextButton(onClick = { appealTarget = null }) { Text("Cancel") } }
        )
    }
}
