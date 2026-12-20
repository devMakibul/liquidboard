package org.futo.inputmethod.latin.uix.settings.pages

import android.icu.text.Transliterator
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.SettingsTextEdit
import org.futo.inputmethod.latin.uix.settings.IOSCardDivider
import org.futo.inputmethod.latin.uix.settings.IOSGroupedCard
import org.futo.inputmethod.latin.uix.settings.IOSLazySettingsScaffold
import org.futo.inputmethod.latin.uix.settings.IOSType
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.SettingsMenus
import org.futo.inputmethod.latin.uix.settings.UserSetting
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.uix.settings.userSettingDecorationOnly

private val LATIN_ASCII = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    Transliterator.getInstance("Latin-ASCII")
} else {
    null
}

private fun normalizeString(s: String): String {
    return (LATIN_ASCII?.let {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            it.transliterate(s)
        } else {
            null
        }
    } ?: s).lowercase()
}

@Composable
private fun searchResults(query: String): List<Pair<UserSettingsMenu, List<UserSetting>>> {
    val resources = LocalResources.current

    val searchTagsByMenu = remember {
        SettingsMenus
            .flatMap { it.settings }
            .filter { it.name != 0 }
            .associate {
                it to run {
                    normalizeString(resources.getString(it.name)) + "\n" +
                        (it.searchTagList?.joinToString("\n") { tag -> normalizeString(resources.getString(tag)) }
                            ?: it.searchTags?.let { tag -> normalizeString(resources.getString(tag)) }
                            ?: "") + "\n" +
                        (it.subtitle?.let { sub -> normalizeString(resources.getString(sub)) } ?: "")
                }
            }
    }

    return remember(query) {
        SettingsMenus.map { menu ->
            menu to menu.settings
                .filter { it.name != 0 && it.appearsInSearch }
                .filter { searchTagsByMenu[it]!!.contains(query) }
        }
    }.filter {
        it.first.visibilityCheck?.invoke() != false
    }.map { v ->
        v.first to v.second.mapNotNull {
            if (it.visibilityCheck?.invoke() == false) {
                if (it.appearInSearchIfVisibilityCheckFailed) {
                    userSettingDecorationOnly {
                        val nav = LocalNavController.current
                        NavigationItem(
                            title = stringResource(it.name),
                            style = NavigationItemStyle.MiscNoArrow,
                            subtitle = stringResource(
                                R.string.settings_search_option_exists_but_disabled,
                                stringResource(v.first.title)
                            ),
                            navigate = {
                                nav!!.navigate(v.first.navPath)
                            }
                        )
                    }
                } else {
                    null
                }
            } else {
                it
            }
        }
    }.filter {
        it.second.isNotEmpty()
    }
}

@Preview(showBackground = true)
@Composable
fun SearchScreen(navController: NavHostController = rememberNavController()) {
    val palette = iosPalette()
    val textFieldValue = remember { mutableStateOf("") }

    val query = normalizeString(textFieldValue.value)
    val results = searchResults(query)

    IOSLazySettingsScaffold(
        title = stringResource(R.string.settings_search_menu_title),
        navController = navController,
        showBack = true
    ) {
            item(key = "__search_input__") {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    SettingsTextEdit(
                        text = textFieldValue,
                        placeholder = stringResource(R.string.settings_search_enter_your_search),
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.sf_magnifyingglass),
                                contentDescription = stringResource(R.string.settings_search_menu_title),
                                tint = palette.onSurfaceMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        autofocus = true
                    )
                }
            }

            if (query.isBlank()) {
                item(key = "__search_empty__") {
                    Text(
                        text = stringResource(R.string.settings_search_enter_your_search),
                        style = IOSType.Subheadline,
                        color = palette.onSurfaceMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 24.dp, vertical = 36.dp)
                            .fillMaxWidth()
                    )
                }
            } else if (results.isEmpty()) {
                item(key = "__search_no_results__") {
                    Text(
                        text = stringResource(R.string.settings_search_no_options_found),
                        style = IOSType.Subheadline,
                        color = palette.onSurfaceMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 24.dp, vertical = 36.dp)
                            .fillMaxWidth()
                    )
                }
            } else {
                items(results, key = { it.first.navPath }) { pair ->
                    val menu = pair.first
                    val settings = pair.second
                    val nav = LocalNavController.current

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { nav!!.navigate(menu.navPath) }
                            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 6.dp),
                        verticalAlignment = CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(menu.title).uppercase(),
                            style = IOSType.SectionHeader,
                            color = palette.accentBlue
                        )
                        Icon(
                            painter = painterResource(R.drawable.sf_chevron_right),
                            contentDescription = null,
                            tint = palette.accentBlue,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    IOSGroupedCard {
                        settings.forEachIndexed { idx, setting ->
                            setting.component()
                            if (idx < settings.lastIndex) {
                                IOSCardDivider(insetStart = 16.dp)
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
