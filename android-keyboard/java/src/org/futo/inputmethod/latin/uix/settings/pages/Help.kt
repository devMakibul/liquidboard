package org.futo.inputmethod.latin.uix.settings.pages

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.updates.openURI

internal fun Context.copyToClipboard(text: CharSequence, label: String = "Copied Text") {
    val clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clipData = ClipData.newPlainText(label, text)
    clipboardManager.setPrimaryClip(clipData)
}

val HelpMenu = UserSettingsMenu(
    title = R.string.help_menu_title,
    navPath = "help", registerNavPath = true,
    settings = listOf(
        userSettingNavigationItem(
            title = R.string.help_menu_website,
            subtitle = R.string.help_menu_website_subtitle,
            style = NavigationItemStyle.Misc,
            navigate = { nav ->
                nav.context.openURI("https://futo.tech/")
            }
        ).copy(searchTags = R.string.help_menu_website_tags),

        userSettingNavigationItem(
            title = R.string.help_menu_documentation,
            subtitle = R.string.help_menu_documentation_subtitle,
            style = NavigationItemStyle.Misc,
            navigate = { nav ->
                nav.context.openURI("https://docs.keyboard.futo.tech/")
            }
        ),
        userSettingNavigationItem(
            title = R.string.help_menu_discord,
            subtitle = R.string.help_menu_discord_subtitle,
            style = NavigationItemStyle.Misc,
            navigate = { nav ->
                nav.context.openURI("https://keyboard.futo.tech/discord")
            }
        ),
        userSettingNavigationItem(
            title = R.string.help_menu_futo_chat,
            subtitle = R.string.help_menu_futo_chat_subtitle,
            style = NavigationItemStyle.Misc,
            navigate = { nav ->
                nav.context.openURI("https://chat.futo.org/")
            }
        ),
        userSettingNavigationItem(
            title = R.string.help_menu_github,
            subtitle = R.string.help_menu_github_subtitle,
            style = NavigationItemStyle.Misc,
            navigate = { nav ->
                nav.context.openURI("https://github.com/futo-org/android-keyboard/issues")
            }
        ),
        userSettingNavigationItem(
            title = R.string.help_menu_email,
            subtitle = R.string.help_menu_email_subtitle,
            style = NavigationItemStyle.Mail,
            navigate = { nav ->
                nav.context.openURI("mailto:keyboard@futo.org")
            }
        ).copy(searchTags = R.string.help_menu_email_tags),
    )
)