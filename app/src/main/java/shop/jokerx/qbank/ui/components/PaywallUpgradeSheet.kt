package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import shop.jokerx.qbank.R
import shop.jokerx.qbank.data.remote.dto.BillingPlanDto
import shop.jokerx.qbank.ui.theme.EmeraldPass
import shop.jokerx.qbank.ui.theme.QbankCobalt

/**
 * Conversion-optimized Full-Bleed Upgrade Sheet (Paywall CRO + Edge-to-Edge).
 * Transparent pricing, clear outcomes, recommended tier highlight, Card & Crypto checkout, cancel anytime.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallUpgradeSheet(
    isOpen: Boolean,
    plans: List<BillingPlanDto>,
    onDismiss: () -> Unit,
    onUpgradeCard: (String) -> Unit,
    onUpgradeCrypto: (String) -> Unit
) {
    if (!isOpen) return
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.88f)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.upgrade_title), style = MaterialTheme.typography.titleLarge, color = QbankCobalt)
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                item {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.upgrade_headline), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        listOf(
                            stringResource(R.string.perk_unlimited_exams),
                            stringResource(R.string.perk_detailed_explanations),
                            stringResource(R.string.perk_official_certificates)
                        ).forEach { perk ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, null, tint = EmeraldPass, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(perk, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background)
                }

                itemsIndexed(plans, key = { _, p -> p.id }) { index, plan ->
                    val isRecommended = index == 0 || plan.name.contains("Year", true) || plan.name.contains("Annual", true)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isRecommended) QbankCobalt.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface)
                            .padding(16.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(plan.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (isRecommended) {
                                Text(
                                    text = stringResource(R.string.recommended_badge),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = QbankCobalt,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        val formattedPrice = plan.priceDisplay
                        if (!formattedPrice.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(formattedPrice, style = MaterialTheme.typography.headlineSmall, color = QbankCobalt)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { onUpgradeCard(plan.id) },
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.pay_with_card))
                            }
                            OutlinedButton(
                                onClick = { onUpgradeCrypto(plan.id) },
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.pay_with_crypto))
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                }

                item {
                    Text(
                        text = stringResource(R.string.billing_transparency_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}
