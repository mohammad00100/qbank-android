package shop.jokerx.qbank.ui.components

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import shop.jokerx.qbank.ui.theme.QbankCobalt

object OnboardingPrefs {
    private const val PREF = "qbank_onboarding_prefs"
    private const val KEY_DONE = "onboarding_done"

    fun isCompleted(context: Context): Boolean =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getBoolean(KEY_DONE, false)

    fun markCompleted(context: Context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putBoolean(KEY_DONE, true).apply()
    }
}

@Composable
fun CalmOnboardingScreen(
    onFinish: (openSignIn: Boolean) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { onFinish(false) }) { Text("Skip") }
        }

        Column(Modifier.fillMaxWidth()) {
            Text(
                text = when (step) {
                    0 -> "Welcome to Qbank"
                    1 -> "Real Aviation Exams & Mistakes"
                    else -> "Ready for Takeoff"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = QbankCobalt
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = when (step) {
                    0 -> "Connect with verified aircraft engineers and pilots in a calm, distraction-free community."
                    1 -> "Practice module exams with server-synced timers, review mistakes offline, and track your pass rate."
                    else -> "Sign in with your jokerx.shop account or explore public discussions as a guest."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (step == 0) {
                Spacer(Modifier.height(24.dp))
                Text("Choose your language / اختر لغتك", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar")) },
                        shape = RoundedCornerShape(999.dp)
                    ) { Text("العربية (RTL)") }
                    FilledTonalButton(
                        onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en")) },
                        shape = RoundedCornerShape(999.dp)
                    ) { Text("English (LTR)") }
                }
            }
        }

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step < 2) {
                Button(
                    onClick = { step++ },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                ) { Text("Continue") }
            } else {
                Button(
                    onClick = { onFinish(true) },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                ) { Text("Sign in / Create Account") }
                OutlinedButton(
                    onClick = { onFinish(false) },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Browse as Guest") }
            }
        }
    }
}
