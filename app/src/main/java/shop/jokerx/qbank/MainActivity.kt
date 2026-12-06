package shop.jokerx.qbank

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import shop.jokerx.qbank.core.security.BiometricLockHelper
import shop.jokerx.qbank.core.theme.AppThemeMode
import shop.jokerx.qbank.core.theme.ThemePrefs
import shop.jokerx.qbank.ui.components.AviationLaunchScreen
import shop.jokerx.qbank.ui.components.CalmOnboardingScreen
import shop.jokerx.qbank.ui.components.OnboardingPrefs
import shop.jokerx.qbank.ui.screens.MainAppShell
import shop.jokerx.qbank.ui.theme.QbankTheme

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ThemePrefs.init(this)
        val rawUri = intent?.dataString
        val shortcutAction = if (rawUri?.startsWith("qbank://shortcut/") == true) rawUri.removePrefix("qbank://shortcut/") else null
        val deepLinkUrl = if (shortcutAction == null) rawUri else null
        val requireLock = BiometricLockHelper.isBiometricLockEnabled(this) && BiometricLockHelper.isBiometricAvailable(this)

        setContent {
            val mode by ThemePrefs.mode.collectAsStateWithLifecycle()
            val readingScale by ThemePrefs.fontScale.collectAsStateWithLifecycle()
            val dark = when (mode) {
                AppThemeMode.DARK, AppThemeMode.OLED_BLACK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            QbankTheme(darkTheme = dark, pureOled = (mode == AppThemeMode.OLED_BLACK), fontScale = readingScale.multiplier) {
                var showLaunchSequence by remember { mutableStateOf(true) }
                var unlocked by remember { mutableStateOf(!requireLock) }
                var showOnboarding by remember { mutableStateOf(!OnboardingPrefs.isCompleted(this@MainActivity)) }

                LaunchedEffect(showLaunchSequence, requireLock) {
                    if (!showLaunchSequence && requireLock && !unlocked) {
                        BiometricLockHelper.authenticate(this@MainActivity, { unlocked = true }, { })
                    }
                }

                when {
                    showLaunchSequence -> {
                        AviationLaunchScreen(onFinished = { showLaunchSequence = false })
                    }
                    !unlocked -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(32.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Qbank Locked", style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = {
                                BiometricLockHelper.authenticate(this@MainActivity, { unlocked = true }, { })
                            }) { Text("Unlock with Biometrics") }
                        }
                    }
                    showOnboarding -> {
                        CalmOnboardingScreen(onFinish = { _ ->
                            OnboardingPrefs.markCompleted(this@MainActivity)
                            showOnboarding = false
                        })
                    }
                    else -> {
                        MainAppShell(initialDeepLink = deepLinkUrl, initialShortcut = shortcutAction)
                    }
                }
            }
        }
    }
}
