package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.Subtypes
import org.futo.inputmethod.latin.uix.KeyboardLayoutPreview
import org.futo.inputmethod.latin.uix.SettingsTextEdit
import org.futo.inputmethod.latin.uix.actions.searchMultiple
import org.futo.inputmethod.latin.uix.settings.IOSCardDivider
import org.futo.inputmethod.latin.uix.settings.IOSCardShape
import org.futo.inputmethod.latin.uix.settings.IOSLazySettingsScaffold
import org.futo.inputmethod.latin.uix.settings.IOSSectionHeader
import org.futo.inputmethod.latin.uix.settings.IOSSettingsScaffold
import org.futo.inputmethod.latin.uix.settings.IOSType
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.Route
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.v2keyboard.LayoutManager
import java.text.Normalizer
import java.util.Locale

private val alphaRegex = Regex("[^a-zA-Z\\s]")
fun normalize(str: String): String {
    return Normalizer.normalize(str, Normalizer.Form.NFD)
        .replace(alphaRegex, "")
}

@Preview
@Composable
fun SelectLanguageScreen(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val palette = iosPalette()

    val layoutMapping = remember { LayoutManager.getLayoutMapping(context) }
    val systemLocale = remember { resources.configuration.locales[0] }
    val textFieldValue = remember { mutableStateOf("") }

    val locales = remember {
        layoutMapping.keys.toList().sortedBy {
            it.getDisplayName(systemLocale)
        }
    }

    val searchKeys = if (textFieldValue.value.isEmpty()) {
        locales
    } else {
        locales.searchMultiple(textFieldValue.value.lowercase(), limitLength = true, maxDistance = Int.MAX_VALUE) {
            listOf(
                it.language,
                Subtypes.getLocaleDisplayName(it, systemLocale),
                Subtypes.getLocaleDisplayName(it, it),
            ).map { s -> normalize(s.lowercase()) }.flatMap { s -> s.split(" ") }.filter { s -> s.isNotBlank() }
        }
    }

    IOSLazySettingsScaffold(
        title = stringResource(R.string.language_settings_select_language),
        navController = navController,
        showBack = true
    ) {
            item(key = "__search_lang__") {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    SettingsTextEdit(
                        text = textFieldValue,
                        icon = {
                            Icon(
                                painterResource(R.drawable.sf_magnifyingglass),
                                contentDescription = stringResource(R.string.settings_search_menu_title),
                                tint = palette.onSurfaceMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        autofocus = true,
                        forceQwerty = true
                    )
                }
            }

            items(searchKeys) {
                NavigationItem(
                    title = Subtypes.getLocaleDisplayName(it, systemLocale),
                    subtitle = Subtypes.getLocaleDisplayName(it, it),
                    style = NavigationItemStyle.Misc,
                    navigate = {
                        navController.navigate(Route.AddLayout(it.toLanguageTag()))
                    }
                )
            }
        }
}

@Composable
fun LayoutPreview(name: String, locale: Locale, onClick: () -> Unit) {
    val context = LocalContext.current
    val palette = iosPalette()
    val layoutName = remember { LayoutManager.getLayout(context, name).name }

    Box(
        Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth()
            .clip(IOSCardShape)
            .background(palette.surfaceContainer, IOSCardShape)
            .border(0.5.dp, palette.outline, IOSCardShape)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KeyboardLayoutPreview(id = name, width = 200.dp, locale = locale)

            Spacer(Modifier.height(8.dp))

            Text(
                layoutName,
                style = IOSType.BodyMedium,
                color = palette.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
fun SelectLayoutsScreen(
    navController: NavHostController = rememberNavController(),
    locale: Locale = Locale.ENGLISH
) {
    val context = LocalContext.current
    val layoutMapping = remember { LayoutManager.getLayoutMapping(context) }

    val relevantLayouts = remember {
        layoutMapping.entries.filter {
            (it.key.language == locale.language) && (it.key.script == locale.script)
        }.flatMap { it.value }.toSet()
    }

    IOSSettingsScaffold(
        title = Subtypes.getLocaleDisplayName(locale, locale),
        navController = navController,
        showBack = true
    ) {
        IOSSectionHeader(stringResource(R.string.language_settings_select_layout))

        relevantLayouts.forEach {
            LayoutPreview(it, locale) {
                Subtypes.addLanguage(context, locale, it)
                for (x in 0 until 3) navController.navigateUp()
                navController.navigate("languages")
            }
        }
    }
}
