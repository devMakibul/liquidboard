package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.booleanResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.uix.SUGGESTION_BLACKLIST
import org.futo.inputmethod.latin.uix.SettingsTextEdit
import org.futo.inputmethod.latin.uix.settings.IOSCardDivider
import org.futo.inputmethod.latin.uix.settings.IOSGroupedCard
import org.futo.inputmethod.latin.uix.settings.IOSSettingsScaffold
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.SettingItem
import org.futo.inputmethod.latin.uix.settings.Tip
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.settings.useSharedPrefsBool
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.uix.settings.userSettingToggleSharedPrefs

@Composable
fun BlacklistedWord(word: String, remove: () -> Unit) {
    val palette = iosPalette()
    SettingItem(word) {
        IconButton(onClick = remove) {
            Icon(
                painter = painterResource(R.drawable.trash),
                contentDescription = stringResource(R.string.prediction_settings_word_blacklist_remove_word_from_blacklist),
                tint = palette.accentRed,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private val blockOffensiveWordsSetting =
    userSettingToggleSharedPrefs(
        title = R.string.prefs_block_potentially_offensive_title,
        subtitle = R.string.prefs_block_potentially_offensive_summary,
        key = Settings.PREF_BLOCK_POTENTIALLY_OFFENSIVE_2,
        default = {
            useSharedPrefsBool(Settings.PREF_BLOCK_POTENTIALLY_OFFENSIVE_LEGACY, true).value
        }
    ).copy(searchTags = R.string.prefs_block_potentially_offensive_tags)

private val blockSlursSetting =
    userSettingToggleSharedPrefs(
        title = R.string.prefs_block_slurs_title,
        subtitle = R.string.prefs_block_slurs_summary,
        key = Settings.PREF_BLOCK_SLURS,
        default = {
            useSharedPrefsBool(Settings.PREF_BLOCK_POTENTIALLY_OFFENSIVE_LEGACY, true).value
        }
    ).copy(
        searchTags = R.string.prefs_block_potentially_offensive_tags,
        visibilityCheck = {
            val legacyVal = useSharedPrefsBool(Settings.PREF_BLOCK_POTENTIALLY_OFFENSIVE_LEGACY, true).value
            useSharedPrefsBool(Settings.PREF_BLOCK_POTENTIALLY_OFFENSIVE_2, legacyVal).value == false
        }
    )

val BlacklistScreenLite = UserSettingsMenu(
    title = R.string.prediction_settings_word_blacklist,
    navPath = "blacklist", registerNavPath = false,
    settings = listOf(
        blockOffensiveWordsSetting,
        blockSlursSetting,
        userSettingNavigationItem(
            title = R.string.prediction_settings_word_blacklist_edit_blacklisted_words_title,
            subtitle = R.string.prediction_settings_word_blacklist_edit_blacklisted_words_subtitle,
            style = NavigationItemStyle.Misc,
            navigateTo = "blacklist"
        )
    )
)

@Preview
@Composable
fun BlacklistScreen(navController: NavHostController = rememberNavController()) {
    val (blacklistedWords, setBlacklistedWords) = useDataStore(key = SUGGESTION_BLACKLIST.key, default = SUGGESTION_BLACKLIST.default)
    val newWord = remember { mutableStateOf("") }

    IOSSettingsScaffold(
        title = stringResource(R.string.prediction_settings_word_blacklist),
        navController = navController,
        showBack = true
    ) {
        IOSGroupedCard {
            blockOffensiveWordsSetting.component()
            if (blockSlursSetting.visibilityCheck?.invoke() != false) {
                IOSCardDivider(insetStart = 16.dp)
                blockSlursSetting.component()
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(Modifier.weight(1f)) {
                SettingsTextEdit(
                    text = newWord,
                    placeholder = stringResource(R.string.prediction_settings_word_blacklist_add)
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iosPalette().accentBlue)
                    .clickable {
                        val trimmed = newWord.value.trim()
                        if (trimmed.isNotEmpty()) {
                            val newSet = blacklistedWords.toMutableSet()
                            newSet.add(trimmed)
                            setBlacklistedWords(newSet)
                            newWord.value = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.plus_circle),
                    contentDescription = stringResource(R.string.prediction_settings_word_blacklist_add),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (blacklistedWords.isEmpty()) {
            Tip(stringResource(R.string.prediction_settings_word_blacklist_none))
        } else {
            val words = blacklistedWords.toList()
            IOSGroupedCard {
                words.forEachIndexed { idx, word ->
                    BlacklistedWord(word = word) {
                        val newSet = blacklistedWords.toMutableSet()
                        newSet.remove(word)
                        setBlacklistedWords(newSet)
                    }
                    if (idx < words.lastIndex) {
                        IOSCardDivider(insetStart = 16.dp)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewBlacklist() {
    Column {
        BlacklistedWord(word = "Hello") {}
        BlacklistedWord(word = "Goodbye") {}
    }
}
