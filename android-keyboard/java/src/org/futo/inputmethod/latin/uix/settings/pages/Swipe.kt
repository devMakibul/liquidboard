package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.futo.inputmethod.latin.DisplayTop4Setting
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.RichInputMethodSubtype
import org.futo.inputmethod.latin.Subtypes
import org.futo.inputmethod.latin.SubtypesSetting
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.uix.AutoFitText
import org.futo.inputmethod.latin.uix.KeyboardLayoutPreview
import org.futo.inputmethod.latin.uix.LocalKeyboardScheme
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.SettingsTextEdit
import org.futo.inputmethod.latin.uix.SuggestionSeparator
import org.futo.inputmethod.latin.uix.getSetting
import org.futo.inputmethod.latin.uix.settings.DropDownPickerSettingItem
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.ScrollableList
import org.futo.inputmethod.latin.uix.settings.SettingRadio
import org.futo.inputmethod.latin.uix.settings.SettingToggleDataStore
import org.futo.inputmethod.latin.uix.settings.SettingToggleRaw
import org.futo.inputmethod.latin.uix.settings.UserSetting
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import org.futo.inputmethod.latin.uix.settings.useSharedPrefsInt
import org.futo.inputmethod.latin.uix.settings.userSettingDecorationOnly
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.uix.settings.userSettingToggleSharedPrefs
import org.futo.inputmethod.latin.uix.suggestionStyleAlternative
import org.futo.inputmethod.latin.uix.suggestionStylePrimary
import org.futo.inputmethod.updates.openURI
import org.futo.inputmethod.v2keyboard.LayoutManager
import java.util.Locale


@Composable
private fun RowScope.PreviewSuggestionItem(word: String, isAutocorrect: Boolean) {
    val color = when(isAutocorrect) {
        true -> LocalKeyboardScheme.current.onSurface
        else -> LocalKeyboardScheme.current.onSurfaceVariant
    }

    val textStyle = when(isAutocorrect) {
        true -> suggestionStylePrimary
        false -> suggestionStyleAlternative
    }.copy(color = color)

    Box(
        modifier = Modifier
            .weight(1.0f)
            .fillMaxHeight()
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            val modifier = Modifier
                .align(Center)
                .padding(2.dp)
            AutoFitText(word, style = textStyle, modifier = modifier)
        }
    }
}

@Composable
private fun PreviewSuggestions(word1: String, word2: String, word3: String, isAlt: Boolean) {
    val palette = org.futo.inputmethod.latin.uix.settings.iosPalette()
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .height(36.dp)
            .background(
                palette.surfaceContainerHigh,
                org.futo.inputmethod.latin.uix.settings.ContinuousSquircle(10.dp)
            )
            .border(
                0.5.dp,
                palette.outline,
                org.futo.inputmethod.latin.uix.settings.ContinuousSquircle(10.dp)
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PreviewSuggestionItem(word1, false)
        SuggestionSeparator()
        PreviewSuggestionItem(word2, !isAlt)
        SuggestionSeparator()
        PreviewSuggestionItem(word3, false)
    }
}

@Composable
private fun englishSubtypes(): List<RichInputMethodSubtype> {
    val subtypes = useDataStoreValue(SubtypesSetting)
    val englishSubtypes = remember(subtypes) {
        subtypes
            .map { Subtypes.convertToSubtype(it) }
            .map { RichInputMethodSubtype(it) }
            .filter { it.locale.language.equals("en", ignoreCase = true) }
    }

    return englishSubtypes
}

@Composable
fun PlaceholderSwipeRemoved() {}

val SwipeMenu = UserSettingsMenu(
    title = R.string.swipe_settings_title,
    navPath = "swipe", registerNavPath = true,
    settings = listOf(
        userSettingToggleSharedPrefs(
            title = R.string.swipe_settings_enable_swipe_typing,
            subtitle = R.string.swipe_settings_enable_swipe_typing_subtitle,
            key = Settings.PREF_GESTURE_INPUT,
            default = {true},
        ),

        userSettingToggleSharedPrefs(
            title = R.string.swipe_settings_sensitive_swipe,
            subtitle = R.string.swipe_settings_sensitive_swipe_subtitle,
            key = Settings.PREF_GESTURE_INPUT_SENSITIVITY,
            default = {false},
        ),

        UserSetting(
            name = R.string.swipe_settings_suggest_mode,
            searchTags = R.string.swipe_settings_suggest_mode_tags
        ) {
            val alt1 = stringResource(R.string.swipe_settings_suggest_mode_alternative_word_1)
            val alt2 = stringResource(R.string.swipe_settings_suggest_mode_alternative_word_2)
            val alt3 = stringResource(R.string.swipe_settings_suggest_mode_alternative_word_3)
            val main = stringResource(R.string.swipe_settings_suggest_mode_used_word)

            val setting = useDataStore(DisplayTop4Setting)

            SettingRadio(
                title = stringResource(R.string.swipe_settings_suggest_mode),
                options = listOf(true, false),
                optionNames = listOf(
                    stringResource(R.string.swipe_settings_suggest_mode_top4_title),
                    stringResource(R.string.swipe_settings_suggest_mode_top3_title),
                ),
                setting = setting,
                subcontent = listOf(
                    { PreviewSuggestions(alt2, alt1, alt3, true) },
                    { PreviewSuggestions(alt1, main, alt2, false) },
                )
            )
        },

        org.futo.inputmethod.latin.uix.settings.userSettingSectionHeader(R.string.swipe_settings_miscellaneous_title),

        UserSetting(name = R.string.morekey_settings_backspace_swipe_to_delete) {
            val setting = useSharedPrefsInt(
                key = Settings.PREF_BACKSPACE_MODE,
                default = Settings.BACKSPACE_MODE_CHARACTERS
            )

            val deleteModes = mapOf(
                Settings.BACKSPACE_MODE_OFF to stringResource(R.string.morekey_settings_backspace_swipe_to_delete_off),
                Settings.BACKSPACE_MODE_CHARACTERS to stringResource(R.string.morekey_settings_backspace_swipe_to_delete_characters),
                Settings.BACKSPACE_MODE_WORDS to stringResource(R.string.morekey_settings_backspace_swipe_to_delete_words),
            )

            DropDownPickerSettingItem(
                label = stringResource(R.string.morekey_settings_backspace_swipe_to_delete),
                options = deleteModes.keys.toList(),
                selection = setting.value,
                onSet = { setting.setValue(it) },
                getDisplayName = { deleteModes[it] ?: "?" },
            )
        },

        UserSetting(name = R.string.morekey_settings_spacebar_swipe_shortcut) {
            val setting = useSharedPrefsInt(
                key = Settings.PREF_SPACEBAR_SWIPE_MODE,
                default = remember { Settings.getInstance().current.mSpacebarSwipeMode }
            )

            val modes = mapOf(
                Settings.SPACEBAR_MODE_OFF to stringResource(R.string.morekey_settings_spacebar_swipe_shortcut_off),
                Settings.SPACEBAR_MODE_CURSOR to stringResource(R.string.morekey_settings_spacebar_swipe_shortcut_cursor),
                Settings.SPACEBAR_MODE_LANGUAGE to stringResource(R.string.morekey_settings_spacebar_swipe_shortcut_language),
            )

            DropDownPickerSettingItem(
                label = stringResource(R.string.morekey_settings_spacebar_swipe_shortcut),
                options = modes.keys.toList(),
                selection = setting.value,
                onSet = { setting.setValue(it) },
                getDisplayName = { modes[it] ?: "?" },
            )
        },
    )
)