package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.ui.res.stringResource
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.Tip
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.userSettingDecorationOnly
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.updates.openURI

val LiquidBoardConnectMenu = UserSettingsMenu(
    title = R.string.liquidboard_connect_title,
    navPath = "liquidboardConnect",
    registerNavPath = true,
    settings = listOf(
        userSettingNavigationItem(
            title = R.string.liquidboard_website_title,
            subtitle = R.string.liquidboard_website_subtitle,
            style = NavigationItemStyle.Misc,
            navigate = { nav ->
                nav.context.openURI("https://liquidboard.makibul.com")
            }
        ),
        userSettingNavigationItem(
            title = R.string.liquidboard_discussions_title,
            subtitle = R.string.liquidboard_discussions_subtitle,
            style = NavigationItemStyle.Misc,
            navigate = { nav ->
                nav.context.openURI("https://t.me/liquidboard")
            }
        )
    )
)

val LiquidBoardOthersMenu = UserSettingsMenu(
    title = R.string.liquidboard_others_title,
    navPath = "liquidboardOthers",
    registerNavPath = true,
    settings = listOf(
        userSettingDecorationOnly {
            Tip(stringResource(R.string.liquidboard_others_futo_banner))
        },
        userSettingNavigationItem(
            title = R.string.credits_menu_title,
            style = NavigationItemStyle.Misc,
            navigateTo = "credits"
        ),
        userSettingNavigationItem(
            title = R.string.help_menu_title,
            style = NavigationItemStyle.Misc,
            navigateTo = "help"
        ),
        userSettingNavigationItem(
            title = R.string.payment_screen_short_title,
            style = NavigationItemStyle.Misc,
            navigateTo = "payment"
        )
    )
)

