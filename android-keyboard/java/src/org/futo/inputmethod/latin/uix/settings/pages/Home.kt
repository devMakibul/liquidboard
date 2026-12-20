package org.futo.inputmethod.latin.uix.settings.pages

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.ATLCompat
import org.futo.inputmethod.latin.BuildConfig
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.SYSTEM_VOICE_INPUT_PACKAGE
import org.futo.inputmethod.latin.uix.TextEditPopupActivity
import org.futo.inputmethod.latin.uix.USE_SYSTEM_VOICE_INPUT
import org.futo.inputmethod.latin.uix.settings.ContinuousSquircle
import org.futo.inputmethod.latin.uix.settings.IOSBadgeIcon
import org.futo.inputmethod.latin.uix.settings.IOSCardDivider
import org.futo.inputmethod.latin.uix.settings.IOSGroupedCard
import org.futo.inputmethod.latin.uix.settings.IOSPillShape
import org.futo.inputmethod.latin.uix.settings.IOSSettingsScaffold
import org.futo.inputmethod.latin.uix.settings.IOSType
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.UserSetting
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.iosGlassSurface
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.uix.settings.iosPressBounce
import org.futo.inputmethod.latin.uix.settings.tabularNums
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.uix.theme.LocalLiquidGlassBackdrop
import org.futo.inputmethod.updates.ConditionalMigrateUpdateNotice

val HomeScreenLite = UserSettingsMenu(
    title = R.string.settings_home_title,
    navPath = "home", registerNavPath = false,
    settings = listOf(
        userSettingNavigationItem(
            title = R.string.language_settings_title,
            style = NavigationItemStyle.HomePrimary,
            navigateTo = "languages",
            icon = R.drawable.sf_globe
        ),
        userSettingNavigationItem(
            title = R.string.settings_keyboard_typing_title,
            style = NavigationItemStyle.HomePrimary,
            navigateTo = "keyboardAndTyping",
            icon = R.drawable.keyboard
        ),
        userSettingNavigationItem(
            title = SwipeMenu.title,
            style = NavigationItemStyle.HomeSecondary,
            navigateTo = SwipeMenu.navPath,
            icon = R.drawable.swipe_icon
        ),
        userSettingNavigationItem(
            title = PredictiveTextMenu.title,
            style = NavigationItemStyle.HomeTertiary,
            navigateTo = PredictiveTextMenu.navPath,
            icon = R.drawable.text_prediction
        ),
        UserSetting(
            name = R.string.voice_input_settings_title
        ) {
            val navController = LocalNavController.current
            val systemVoiceInputPkg = useDataStoreValue(SYSTEM_VOICE_INPUT_PACKAGE)
            val useSystemVoiceInput = useDataStoreValue(USE_SYSTEM_VOICE_INPUT)
            org.futo.inputmethod.latin.uix.settings.NavigationItem(
                title = stringResource(R.string.voice_input_settings_title),
                subtitle = if (useSystemVoiceInput) {
                    val name = usePackageReadableName(systemVoiceInputPkg) ?: systemVoiceInputPkg
                    stringResource(R.string.voice_input_settings_builtin_disabled_notice2, name)
                } else null,
                style = NavigationItemStyle.HomePrimary,
                icon = painterResource(R.drawable.sf_mic_fill),
                navigate = { navController!!.navigate(VoiceInputMenu.navPath) }
            )
        },
        userSettingNavigationItem(
            title = R.string.action_clipboard_manager_title,
            style = NavigationItemStyle.HomeTertiary,
            navigateTo = "actions/clipboard_history",
            icon = R.drawable.sf_clipboard
        ),
        userSettingNavigationItem(
            title = R.string.action_settings_title,
            style = NavigationItemStyle.HomeSecondary,
            navigateTo = "actions",
            icon = R.drawable.sf_face_smiling
        ),
        userSettingNavigationItem(
            title = R.string.theme_settings_title,
            style = NavigationItemStyle.HomeTertiary,
            navigateTo = "themes",
            icon = R.drawable.themes
        ),
        userSettingNavigationItem(
            title = R.string.misc_settings_title,
            style = NavigationItemStyle.Misc,
            navigateTo = "misc",
            icon = R.drawable.sf_gearshape
        ),
        userSettingNavigationItem(
            title = R.string.liquidboard_connect_title,
            style = NavigationItemStyle.Misc,
            navigateTo = "liquidboardConnect",
            icon = R.drawable.sf_globe
        ),
        userSettingNavigationItem(
            title = R.string.liquidboard_others_title,
            style = NavigationItemStyle.Misc,
            navigateTo = "liquidboardOthers",
            icon = R.drawable.sf_ellipsis
        ),
        userSettingNavigationItem(
            title = R.string.dev_settings_title,
            style = NavigationItemStyle.Misc,
            navigateTo = "developer",
            icon = R.drawable.code
        ).copy(
            visibilityCheck = {
                useDataStoreValue(IS_DEVELOPER) == true || LocalInspectionMode.current
            }
        ),
    )
)

@Composable
private fun IOSHomeRow(
    title: String,
    iconRes: Int,
    badgeColor: Color,
    onClick: () -> Unit,
    subtitle: String? = null,
    badgeTint: Color = Color.White,
) {
    val palette = iosPalette()
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = CenterVertically
    ) {
        IOSBadgeIcon(
            iconRes = iconRes,
            backgroundColor = badgeColor,
            iconTint = badgeTint
        )
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = IOSType.BodyMedium,
                color = palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = IOSType.Footnote,
                    color = palette.onSurfaceMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            painter = painterResource(R.drawable.sf_chevron_right),
            contentDescription = null,
            tint = palette.onSurfaceMuted.copy(alpha = 0.65f),
            modifier = Modifier.size(14.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreen(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val palette = iosPalette()
    val isDeveloper = useDataStoreValue(IS_DEVELOPER)
    val isPaid = useDataStoreValue(IS_ALREADY_PAID)

    val systemVoiceInputPkg = useDataStoreValue(SYSTEM_VOICE_INPUT_PACKAGE)
    val useSystemVoiceInput = useDataStoreValue(USE_SYSTEM_VOICE_INPUT)
    val voiceSubtitle = if (useSystemVoiceInput) {
        val name = usePackageReadableName(systemVoiceInputPkg) ?: systemVoiceInputPkg
        stringResource(R.string.voice_input_settings_builtin_disabled_notice2, name)
    } else null

    IOSSettingsScaffold(
        title = "",
        navController = navController,
        showBack = false,
        bottomOverlay = { bottomInset ->
            val backdrop = LocalLiquidGlassBackdrop.current
            val barInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, bottom = bottomInset + 14.dp),
                verticalAlignment = CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .iosPressBounce(barInteraction, scaleDown = 0.97f)
                        .iosGlassSurface(
                            backdrop = backdrop,
                            palette = palette,
                            shape = IOSPillShape,
                            blurRadius = 12.dp,
                            refractionHeight = 14.dp,
                            refractionAmount = 26.dp,
                            tint = palette.glassPillTint
                        )
                        .clickable(
                            interactionSource = barInteraction,
                            indication = null
                        ) {
                            context.startActivity(Intent(context, TextEditPopupActivity::class.java))
                        }
                        .padding(horizontal = 18.dp),
                    verticalAlignment = CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.sf_text_edit),
                        contentDescription = null,
                        tint = palette.accentBlue,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.settings_try_typing_here),
                        style = IOSType.Body,
                        color = palette.onSurfaceMuted
                    )
                }
            }
        }
    ) {
        // Branded Large Title Header + Version pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 10.dp),
            verticalAlignment = CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.english_ime_name),
                style = IOSType.LargeTitle,
                color = palette.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            )

            Box(
                modifier = Modifier
                    .clip(IOSPillShape)
                    .background(palette.surfaceContainer)
                    .border(0.5.dp, palette.outline, IOSPillShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = IOSType.Caption.tabularNums(),
                    color = palette.onSurfaceMuted
                )
            }
        }

        // iOS Search Pill
        val searchInteraction = remember { MutableInteractionSource() }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .height(42.dp)
                .iosPressBounce(searchInteraction, scaleDown = 0.98f)
                .clip(ContinuousSquircle(13.dp))
                .background(palette.surfaceContainer)
                .border(0.5.dp, palette.outline, ContinuousSquircle(13.dp))
                .clickable(
                    interactionSource = searchInteraction,
                    indication = null
                ) { navController.navigate("search") }
                .padding(horizontal = 14.dp),
            verticalAlignment = CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.sf_magnifyingglass),
                contentDescription = stringResource(R.string.settings_search_menu_title),
                tint = palette.onSurfaceMuted,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.settings_search_menu_title),
                style = IOSType.Body,
                color = palette.onSurfaceMuted
            )
        }

        Spacer(Modifier.height(6.dp))

        ConditionalMigrateUpdateNotice()
        ConditionalUnpaidNoticeWithNav(navController)

        if (LocalInspectionMode.current) {
            Spacer(Modifier.height(6.dp))
            IOSGroupedCard {
                IOSHomeRow(
                    title = "Launcher",
                    iconRes = R.drawable.keyboard,
                    badgeColor = palette.accentSlate,
                    onClick = { ATLCompat.launchKeyboard(context, false) }
                )
                IOSCardDivider(insetStart = 60.dp)
                IOSHomeRow(
                    title = "Launcher Settings",
                    iconRes = R.drawable.settings,
                    badgeColor = palette.accentSlate,
                    onClick = { ATLCompat.launchKeyboard(context, true) }
                )
            }
        }

        // Section 1: Input & Languages
        IOSGroupedCard(title = stringResource(R.string.settings_section_input)) {
            IOSHomeRow(
                title = stringResource(R.string.language_settings_title),
                iconRes = R.drawable.sf_globe,
                badgeColor = palette.accentBlue,
                onClick = { navController.navigate("languages") }
            )
            IOSCardDivider(insetStart = 60.dp)
            IOSHomeRow(
                title = stringResource(R.string.settings_keyboard_typing_title),
                iconRes = R.drawable.keyboard,
                badgeColor = palette.accentIndigo,
                onClick = { navController.navigate("keyboardAndTyping") }
            )
            IOSCardDivider(insetStart = 60.dp)
            IOSHomeRow(
                title = stringResource(SwipeMenu.title),
                iconRes = R.drawable.swipe_icon,
                badgeColor = palette.accentTeal,
                onClick = { navController.navigate(SwipeMenu.navPath) }
            )
            IOSCardDivider(insetStart = 60.dp)
            IOSHomeRow(
                title = stringResource(PredictiveTextMenu.title),
                iconRes = R.drawable.text_prediction,
                badgeColor = palette.accentGreen,
                onClick = { navController.navigate(PredictiveTextMenu.navPath) }
            )
            IOSCardDivider(insetStart = 60.dp)
            IOSHomeRow(
                title = stringResource(R.string.voice_input_settings_title),
                subtitle = voiceSubtitle,
                iconRes = R.drawable.sf_mic_fill,
                badgeColor = palette.accentOrange,
                onClick = { navController.navigate(VoiceInputMenu.navPath) }
            )
            IOSCardDivider(insetStart = 60.dp)
            IOSHomeRow(
                title = stringResource(R.string.action_clipboard_manager_title),
                iconRes = R.drawable.sf_clipboard,
                badgeColor = palette.accentIndigo,
                onClick = { navController.navigate("actions/clipboard_history") }
            )
        }

        Spacer(Modifier.height(6.dp))

        // Section 2: Appearance & Toolbar
        IOSGroupedCard(title = stringResource(R.string.settings_section_appearance)) {
            IOSHomeRow(
                title = stringResource(R.string.theme_settings_title),
                iconRes = R.drawable.themes,
                badgeColor = palette.accentPurple,
                onClick = { navController.navigate("themes") }
            )
            IOSCardDivider(insetStart = 60.dp)
            IOSHomeRow(
                title = stringResource(R.string.action_settings_title),
                iconRes = R.drawable.smile,
                badgeColor = palette.accentOrange,
                onClick = { navController.navigate("actions") }
            )
        }

        Spacer(Modifier.height(6.dp))

        // Section 3: Data, Help & About
        IOSGroupedCard(title = stringResource(R.string.settings_section_more)) {
            IOSHomeRow(
                title = stringResource(R.string.misc_settings_title),
                iconRes = R.drawable.settings,
                badgeColor = palette.accentSlate,
                onClick = { navController.navigate("misc") }
            )
            IOSCardDivider(insetStart = 60.dp)
            IOSHomeRow(
                title = stringResource(R.string.liquidboard_connect_title),
                iconRes = R.drawable.sf_globe,
                badgeColor = palette.accentBlue,
                onClick = { navController.navigate("liquidboardConnect") }
            )
            IOSCardDivider(insetStart = 60.dp)
            IOSHomeRow(
                title = stringResource(R.string.liquidboard_others_title),
                iconRes = R.drawable.more_horizontal,
                badgeColor = palette.accentTeal,
                onClick = { navController.navigate("liquidboardOthers") }
            )
        }

        // Section 4: Developer
        if (isDeveloper || LocalInspectionMode.current) {
            Spacer(Modifier.height(6.dp))
            IOSGroupedCard {
                IOSHomeRow(
                    title = stringResource(R.string.dev_settings_title),
                    iconRes = R.drawable.code,
                    badgeColor = palette.accentOrange,
                    onClick = { navController.navigate("developer") }
                )
            }
        }
    }
}
