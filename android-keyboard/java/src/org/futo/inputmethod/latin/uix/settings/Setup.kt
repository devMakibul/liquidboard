package org.futo.inputmethod.latin.uix.settings

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.coroutines.runBlocking
import org.futo.inputmethod.latin.BuildConfig
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.SettingsKey
import org.futo.inputmethod.latin.uix.setSetting
import org.futo.inputmethod.updates.openURI

@Composable
fun SetupContainer(inner: @Composable () -> Unit) {
    val palette = iosPalette()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.surface)
            .padding(top = statusTop + 24.dp, bottom = navBottom + 24.dp, start = 20.dp, end = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(ContinuousSquircle(24.dp))
                    .background(palette.accentBlue.copy(alpha = if (palette.isDark) 0.22f else 0.12f))
                    .border(
                        0.75.dp,
                        palette.accentBlue.copy(alpha = 0.35f),
                        ContinuousSquircle(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = palette.accentBlue
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.english_ime_name),
                style = IOSType.LargeTitle,
                color = palette.onSurface,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(IOSCardShape)
                .background(palette.surfaceContainer)
                .border(0.5.dp, palette.outline, IOSCardShape)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            inner()
        }
    }
}

@Composable
fun Step(fraction: Float, text: String) {
    val palette = iosPalette()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                this.text = AnnotatedString(text)
            },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = IOSType.SectionHeader,
            color = palette.accentBlue
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(IOSPillShape)
                .background(palette.surfaceContainerHigh)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(IOSPillShape)
                    .background(palette.accentBlue)
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
fun SetupEnableIME() {
    val context = LocalContext.current
    val palette = iosPalette()

    val launchImeOptions = {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
        intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY
        context.startActivity(intent)
    }

    SetupContainer {
        Step(fraction = 1.0f / 3.0f, text = stringResource(R.string.setup_step_1))

        Text(
            text = stringResource(R.string.setup_welcome_text),
            style = IOSType.Body,
            color = palette.onSurface
        )

        IOSPrimaryButton(
            text = stringResource(R.string.setup_open_input_settings),
            onClick = launchImeOptions
        )
    }
}

@Composable
@Preview(showBackground = true)
fun SetupChangeDefaultIME(doublePackage: Boolean = true) {
    val context = LocalContext.current
    val palette = iosPalette()

    val launchImeOptions = {
        val inputMethodManager =
            context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.showInputMethodPicker()
        (context as SettingsActivity).updateSystemState()
    }

    SetupContainer {
        if (doublePackage) {
            WarningTip(stringResource(R.string.setup_warning_multiple_versions))
        }

        Step(fraction = 2.0f / 3.0f, text = stringResource(R.string.setup_step_2))

        Text(
            text = stringResource(R.string.setup_active_input_method),
            style = IOSType.Body,
            color = palette.onSurface
        )

        IOSPrimaryButton(
            text = stringResource(R.string.setup_switch_input_methods),
            onClick = launchImeOptions
        )
    }
}

val DirectBootWarningDismissed = SettingsKey(
    booleanPreferencesKey("nightly_setup_direct_boot_warning_dismissed"),
    false
)

@Composable
fun needsToShowDirectBootWarning(): Boolean {
    if (BuildConfig.FLAVOR != "unstable") return false

    val context = LocalContext.current
    val isGraphene = remember {
        context.packageManager.systemAvailableFeatures.any { it.name?.contains("grapheneos") == true }
            || Build.HOST == "r-0123456789abcdef-0123"
    }
    if (!isGraphene) return false

    return !useDataStoreValue(DirectBootWarningDismissed)
}

@Composable
@Preview(showBackground = true)
fun SetupDirectBootWarning() {
    val context = LocalContext.current
    val palette = iosPalette()

    SetupContainer {
        WarningTip(
            "You're running an unstable nightly build on an OS that may disable USB-C. Do not rely on unstable software as your only way to unlock your phone."
        )

        Text(
            text = "We strongly advise using a PIN screen lock instead of a Password lock, or keeping USB-C enabled.",
            style = IOSType.Subheadline,
            color = palette.onSurfaceMuted
        )

        IOSSecondaryButton(
            text = "Read more information",
            onClick = {
                context.openURI("https://docs.keyboard.futo.tech/improvements/nightly#risk-of-using-nightly-with-password-screen-lock-type")
            }
        )

        IOSPrimaryButton(
            text = "Acknowledge (will not show again)",
            onClick = {
                runBlocking { context.setSetting(DirectBootWarningDismissed, true) }
            }
        )
    }
}
