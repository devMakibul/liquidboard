package org.futo.inputmethod.latin.uix.settings.pages.pdict

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.futo.inputmethod.engine.GlobalIMEMessage
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.Subtypes
import org.futo.inputmethod.latin.SubtypesSetting
import org.futo.inputmethod.latin.localeFromString
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.uix.IMPORT_SETTINGS_REQUEST
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.PersonalWord
import org.futo.inputmethod.latin.uix.SettingsTextEdit
import org.futo.inputmethod.latin.uix.UserDictionaryIO
import org.futo.inputmethod.latin.uix.findActivity
import org.futo.inputmethod.latin.uix.getImportedUserDictFilesForLocale
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.Route
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.ScrollableList
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import java.util.Locale
import kotlin.collections.get

private data class ExceptionalPersonalDictionaryViewConfiguration(
    val supported: Boolean,
    val wordPopupDialog: @Composable (PersonalWord?, Locale?) -> Unit = {_, _ ->},
    val transformNavWord: (PersonalWord) -> PersonalWord = { it }
)

private val ExceptionalPersonalDictionaryLanguages = mapOf(
    "ja" to ExceptionalPersonalDictionaryViewConfiguration(
        supported = true,
        wordPopupDialog = { a, b -> JapaneseWordPopupDialog(a?.let { decodeJapanesePersonalWord(it) }, b) },
        transformNavWord = { word -> decodeJapanesePersonalWord(word)?.let {
            word.copy(word = it.output, shortcut = it.furigana)
        } ?: word }
    ),
    "zh" to ExceptionalPersonalDictionaryViewConfiguration(supported = false)
)

@Composable
@Preview
fun WordPopupDialog(selectedWord: PersonalWord? = null, locale: Locale? = null) {
    val exception = ExceptionalPersonalDictionaryLanguages[locale?.language]
    if(exception != null) {
        return exception.wordPopupDialog(selectedWord, locale)
    }

    val navController = LocalNavController.current
    val context = LocalContext.current
    val word = remember { mutableStateOf(selectedWord?.word ?: "") }
    val shortcut = remember { mutableStateOf(selectedWord?.shortcut ?: "") }
    val palette = org.futo.inputmethod.latin.uix.settings.iosPalette()

    val shortcutError = remember(shortcut.value) {
        shortcut.value.firstOrNull()?.let {
            Settings.getInstance().current.isWordCodePoint(it.code)
        } == false
    }

    org.futo.inputmethod.latin.uix.settings.IOSAlertDialog(
        onDismissRequest = { navController!!.navigateUp() },
        title = if (selectedWord == null) {
            stringResource(R.string.user_dict_settings_add_dialog_title)
        } else {
            stringResource(R.string.user_dict_settings_edit_dialog_title)
        },
        body = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.user_dict_settings_add_word_option_name),
                    style = org.futo.inputmethod.latin.uix.settings.IOSType.Footnote,
                    color = palette.onSurfaceMuted
                )
                SettingsTextEdit(
                    word,
                    placeholder = stringResource(R.string.user_dict_settings_add_word_hint)
                )

                Text(
                    stringResource(R.string.user_dict_settings_add_shortcut_option_name),
                    style = org.futo.inputmethod.latin.uix.settings.IOSType.Footnote,
                    color = palette.onSurfaceMuted
                )
                SettingsTextEdit(
                    shortcut,
                    placeholder = stringResource(R.string.user_dict_settings_add_shortcut_hint),
                    error = shortcutError
                )

                if (shortcutError) {
                    Text(
                        stringResource(R.string.personal_dictionary_shortcut_error_symbols),
                        color = palette.accentRed,
                        style = org.futo.inputmethod.latin.uix.settings.IOSType.Footnote
                    )
                }

                if (selectedWord != null) {
                    TextButton(
                        onClick = {
                            val udictIo = UserDictionaryIO(context)
                            udictIo.remove(listOf(selectedWord))
                            navController!!.navigateUp()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = palette.accentRed)
                    ) {
                        Text(stringResource(R.string.user_dict_settings_delete))
                    }
                }
            }
        },
        confirmText = stringResource(R.string.user_dict_settings_add_dialog_confirm),
        onConfirm = {
            if (word.value.isNotBlank()) {
                val udictIo = UserDictionaryIO(context)
                if (selectedWord != null) {
                    udictIo.remove(listOf(selectedWord))
                }
                val wordToAdd = PersonalWord(
                    word = word.value,
                    shortcut = shortcut.value.ifEmpty { null },
                    locale = locale?.toString(),
                    frequency = 250,
                    appId = 0,
                )
                udictIo.put(listOf(wordToAdd), clear = false)
                navController!!.navigateUp()
            }
        },
        dismissText = stringResource(R.string.action_emoji_clear_recent_emojis_cancel),
        onDismiss = { navController!!.navigateUp() }
    )
}

@Composable
@Preview
fun WordPopupDialogF(selectedWord: String? = null, locale: Locale? = null) {
    val word = remember(selectedWord) {
        selectedWord?.let { Json.decodeFromString<PersonalWord>(it) }
    }
    WordPopupDialog(word, locale)
}


@Composable
fun PersonalDictionaryLanguageListForLocale(
    navController: NavHostController,
    backStackEntry: NavBackStackEntry,
    locale: Locale?
) {
    val context = LocalContext.current
    val refreshCounter = remember { mutableIntStateOf(0) }
    val dict = remember { UserDictionaryIO(context) }

    LaunchedEffect(Unit) {
        GlobalIMEMessage.collect {
            refreshCounter.intValue += 1
        }
    }

    DisposableEffect(backStackEntry) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshCounter.intValue += 1
            }
        }

        backStackEntry.lifecycle.addObserver(observer)

        onDispose {
            backStackEntry.lifecycle.removeObserver(observer)
        }
    }

    val words = remember(refreshCounter.intValue) {
        dict.get().filter { it.locale?.let { localeFromString(it) } == locale }
    }
    val files = remember(refreshCounter.intValue) {
        getImportedUserDictFilesForLocale(context, locale ?: return@remember emptyList())
    }
    val pageTitle = locale?.getDisplayName(LocalConfiguration.current.locale)
        ?: stringResource(R.string.user_dict_settings_all_languages)

    org.futo.inputmethod.latin.uix.settings.IOSLazySettingsScaffold(
        title = pageTitle,
        navController = navController,
        showBack = true
    ) {
            if (localeSupportsFileImport(locale) || files.isNotEmpty()) {
                item(key = "__imported_files__") {
                    org.futo.inputmethod.latin.uix.settings.IOSGroupedCard(
                        title = stringResource(R.string.personal_dictionary_imported_additional_files_list_header)
                    ) {
                        NavigationItem(
                            title = stringResource(R.string.personal_dictionary_import_additional_file),
                            style = NavigationItemStyle.HomePrimary,
                            navigate = {
                                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                                    addCategory(Intent.CATEGORY_OPENABLE)
                                    type = "text/plain"
                                }
                                findActivity(context)!!.startActivityForResult(intent, IMPORT_SETTINGS_REQUEST)
                            },
                            icon = painterResource(R.drawable.plus_circle)
                        )
                        files.forEach { fileItem ->
                            org.futo.inputmethod.latin.uix.settings.IOSCardDivider(insetStart = 16.dp)
                            NavigationItem(
                                title = fileItem.second,
                                style = NavigationItemStyle.MiscNoArrow,
                                navigate = {
                                    navController.navigate(Route.PersonalDictDelete(fileItem.first.name))
                                },
                                icon = painterResource(R.drawable.file_text)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            item(key = "__add_word__") {
                org.futo.inputmethod.latin.uix.settings.IOSGroupedCard(
                    title = if (localeSupportsFileImport(locale) || files.isNotEmpty()) {
                        stringResource(R.string.personal_dictionary_words_list_header)
                    } else null
                ) {
                    NavigationItem(
                        title = stringResource(R.string.user_dict_settings_add_menu_title),
                        style = NavigationItemStyle.HomePrimary,
                        navigate = {
                            navController.navigate(Route.PersonalDictWord(locale?.toLanguageTag(), null))
                        },
                        icon = painterResource(R.drawable.plus_circle)
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            if (words.isNotEmpty()) {
                item(key = "__words_card__") {
                    org.futo.inputmethod.latin.uix.settings.IOSGroupedCard {
                        words.forEachIndexed { idx, w ->
                            val transformed = ExceptionalPersonalDictionaryLanguages[locale?.language]?.transformNavWord(w) ?: w
                            NavigationItem(
                                title = transformed.word,
                                subtitle = transformed.shortcut,
                                style = NavigationItemStyle.Misc,
                                navigate = {
                                    navController.navigate(Route.PersonalDictWord(locale?.toLanguageTag(), Json.encodeToString(w)))
                                }
                            )
                            if (idx < words.lastIndex) {
                                org.futo.inputmethod.latin.uix.settings.IOSCardDivider(insetStart = 16.dp)
                            }
                        }
                    }
                }
            }
        }
}

@Composable
@Preview(showBackground = true)
fun PersonalDictionaryLanguageList() {
    val nav = LocalNavController.current
    val context = LocalContext.current
    val words = if (!LocalInspectionMode.current) {
        remember { UserDictionaryIO(context).get() }
    } else {
        listOf(PersonalWord(word = "word", frequency = 0, locale = "en", appId = 0, shortcut = null))
    }
    val enabledLanguages = useDataStoreValue(SubtypesSetting).map {
        Subtypes.getLocale(Subtypes.convertToSubtype(it))
    }
    val languages = (words.mapNotNull { it.locale }.map { localeFromString(it) } + enabledLanguages)
        .toSet().map { locale ->
            locale to words.count { it.locale?.let { l -> localeFromString(l) } == locale }
        }
    val allLanguagesCount = words.count { it.locale == null }

    val supportedLanguages = languages.filter {
        ExceptionalPersonalDictionaryLanguages[it.first.language]?.supported != false
    }

    org.futo.inputmethod.latin.uix.settings.IOSSettingsScaffold(
        title = stringResource(R.string.edit_personal_dictionary),
        navController = nav,
        showBack = true
    ) {
        org.futo.inputmethod.latin.uix.settings.IOSGroupedCard {
            NavigationItem(
                title = stringResource(R.string.user_dict_settings_all_languages),
                subtitle = pluralStringResource(R.plurals.personal_dictionary_language_word_count, allLanguagesCount, allLanguagesCount),
                style = NavigationItemStyle.Misc,
                navigate = {
                    nav!!.navigate(Route.PersonalDictList(null))
                }
            )
            supportedLanguages.forEach { langPair ->
                org.futo.inputmethod.latin.uix.settings.IOSCardDivider(insetStart = 16.dp)
                NavigationItem(
                    title = langPair.first.getDisplayName(LocalConfiguration.current.locale),
                    subtitle = pluralStringResource(R.plurals.personal_dictionary_language_word_count, langPair.second, langPair.second),
                    style = NavigationItemStyle.Misc,
                    navigate = {
                        nav!!.navigate(Route.PersonalDictList(langPair.first.toLanguageTag()))
                    }
                )
            }
        }
    }
}