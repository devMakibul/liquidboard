package org.futo.inputmethod.latin.uix.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.SettingsKey

data class UserSetting(
    @StringRes val name: Int,
    @StringRes val subtitle: Int? = null,
    @StringRes val searchTags: Int? = null,
    val searchTagList: List<Int>? = null,
    val visibilityCheck: (@Composable () -> Boolean)? = null,
    val appearInSearchIfVisibilityCheckFailed: Boolean = true,
    val appearsInSearch: Boolean = true,
    val isStandalone: Boolean = false,
    @StringRes val sectionHeaderTitle: Int = 0,
    val component: @Composable () -> Unit,
)

data class UserSettingsMenu(
    @StringRes val title: Int,
    val navPath: String,
    val registerNavPath: Boolean,
    val settings: List<UserSetting>,
    val visibilityCheck: (@Composable () -> Boolean)? = null,
    @StringRes val searchTags: Int? = null,
)

fun userSettingNavigationItem(
    @StringRes title: Int,
    style: NavigationItemStyle,
    navigateTo: String? = null,
    navigate: ((NavHostController) -> Unit)? = null,
    @StringRes subtitle: Int? = null,
    icon: Int? = null,
    badgeColor: Color? = null,
): UserSetting = UserSetting(
    name = title,
    subtitle = subtitle,
    component = {
        val navController = LocalNavController.current
        NavigationItem(
            title = stringResource(title),
            style = style,
            navigate = {
                navigate?.invoke(navController!!) ?: navController!!.navigate(navigateTo!!)
            },
            icon = if (icon != null && badgeColor == null) painterResource(icon) else null,
            subtitle = subtitle?.let { stringResource(it) }
        )
    }
)

fun userSettingToggleSharedPrefs(
    @StringRes title: Int,
    key: String,
    default: @Composable () -> Boolean,
    @StringRes subtitle: Int? = null,
    disabled: @Composable () -> Boolean = { false },
    @StringRes disabledSubtitle: Int? = null,
    icon: (@Composable () -> Unit)? = null,
    submenu: String? = null,
    onSubmenuNavigate: ((NavHostController) -> Unit)? = null,
): UserSetting = UserSetting(
    name = title,
    subtitle = subtitle,
    component = {
        val navController = LocalNavController.current
        val resolvedSubmenu = onSubmenuNavigate ?: submenu?.let { path -> { nav: NavHostController -> nav.navigate(path) } }
        SettingToggleSharedPrefs(
            title = stringResource(title),
            key = key,
            default = default(),
            subtitle = subtitle?.let { stringResource(it) },
            disabledSubtitle = disabledSubtitle?.let { stringResource(it) },
            disabled = disabled(),
            icon = icon,
            onSubmenuNavigate = resolvedSubmenu?.let { { it(navController!!) } }
        )
    }
)

fun userSettingToggleDataStore(
    @StringRes title: Int,
    setting: SettingsKey<Boolean>,
    @StringRes subtitle: Int? = null,
    disabled: @Composable () -> Boolean = { false },
    @StringRes disabledSubtitle: Int? = null,
    icon: (@Composable () -> Unit)? = null,
    submenu: String? = null,
    onSubmenuNavigate: ((NavHostController) -> Unit)? = null,
): UserSetting = UserSetting(
    name = title,
    subtitle = subtitle,
    component = {
        val navController = LocalNavController.current
        val resolvedSubmenu = onSubmenuNavigate ?: submenu?.let { path -> { nav: NavHostController -> nav.navigate(path) } }
        SettingToggleDataStore(
            title = stringResource(title),
            setting = setting,
            subtitle = subtitle?.let { stringResource(it) },
            disabledSubtitle = disabledSubtitle?.let { stringResource(it) },
            disabled = disabled(),
            icon = icon,
            onSubmenuNavigate = resolvedSubmenu?.let { { it(navController!!) } }
        )
    }
)

fun userSettingDecorationOnly(
    isStandalone: Boolean = true,
    decoration: @Composable () -> Unit
): UserSetting = UserSetting(
    name = 0,
    appearsInSearch = false,
    isStandalone = isStandalone,
    component = decoration
)

fun userSettingSectionHeader(
    @StringRes title: Int
): UserSetting = UserSetting(
    name = 0,
    appearsInSearch = false,
    isStandalone = true,
    sectionHeaderTitle = title,
    component = {
        IOSSectionHeader(stringResource(title))
    }
)

private sealed interface MenuGroupBlock {
    data class SectionHeader(@StringRes val titleRes: Int) : MenuGroupBlock
    data class Standalone(val item: UserSetting) : MenuGroupBlock
    data class CardGroup(
        @StringRes val headerRes: Int = 0,
        val items: List<UserSetting>
    ) : MenuGroupBlock
}

@Composable
fun UserSettingsMenu.render(
    showTitle: Boolean = true,
    showBack: Boolean = false
) {
    val navController = LocalNavController.current
    if (showTitle) {
        ScreenTitle(stringResource(title), showBack = showBack, navController = navController)
    }

    val visibleItems = settings.filter {
        it.visibilityCheck == null || it.visibilityCheck.invoke()
    }

    // Group contiguous in-card settings cleanly into iOS grouped cards
    val blocks = mutableListOf<MenuGroupBlock>()
    var pendingHeaderRes = 0
    val currentCardItems = mutableListOf<UserSetting>()

    fun flushCard() {
        if (currentCardItems.isNotEmpty()) {
            blocks.add(MenuGroupBlock.CardGroup(pendingHeaderRes, currentCardItems.toList()))
            currentCardItems.clear()
            pendingHeaderRes = 0
        } else if (pendingHeaderRes != 0) {
            blocks.add(MenuGroupBlock.SectionHeader(pendingHeaderRes))
            pendingHeaderRes = 0
        }
    }

    visibleItems.forEach { item ->
        when {
            item.sectionHeaderTitle != 0 -> {
                flushCard()
                pendingHeaderRes = item.sectionHeaderTitle
            }
            item.isStandalone -> {
                flushCard()
                blocks.add(MenuGroupBlock.Standalone(item))
            }
            else -> {
                currentCardItems.add(item)
            }
        }
    }
    flushCard()

    blocks.forEach { block ->
        when (block) {
            is MenuGroupBlock.SectionHeader -> {
                IOSSectionHeader(stringResource(block.titleRes))
            }
            is MenuGroupBlock.Standalone -> {
                block.item.component()
            }
            is MenuGroupBlock.CardGroup -> {
                Spacer(Modifier.height(6.dp))
                IOSGroupedCard(
                    title = if (block.headerRes != 0) stringResource(block.headerRes) else null
                ) {
                    block.items.forEachIndexed { idx, setting ->
                        setting.component()
                        if (idx < block.items.lastIndex) {
                            IOSCardDivider(insetStart = 16.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserSettingsMenuScreen(menu: UserSettingsMenu) {
    val navController = LocalNavController.current
    IOSSettingsScaffold(
        title = stringResource(menu.title),
        navController = navController,
        showBack = true
    ) {
        menu.render(showTitle = false, showBack = false)
    }
}
