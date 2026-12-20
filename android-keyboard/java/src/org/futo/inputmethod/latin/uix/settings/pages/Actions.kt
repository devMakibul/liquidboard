package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.SettingsKey
import org.futo.inputmethod.latin.uix.actions.ActionsEditor
import org.futo.inputmethod.latin.uix.settings.IOSCardShape
import org.futo.inputmethod.latin.uix.settings.IOSFloatingBackButton
import org.futo.inputmethod.latin.uix.settings.IOSType
import org.futo.inputmethod.latin.uix.settings.LocalIOSSettingsPalette
import org.futo.inputmethod.latin.uix.settings.LocalInsideIOSCard
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.ProgressiveBlurEdge
import org.futo.inputmethod.latin.uix.settings.SettingToggleDataStore
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.uix.settings.userSettingToggleDataStore
import org.futo.inputmethod.latin.uix.theme.LocalLiquidGlassBackdrop

val ShowTopBarIconsBackgroundSetting = SettingsKey(
    booleanPreferencesKey("show_top_bar_icons_background"),
    false
)

val ActionsScreen = UserSettingsMenu(
    title = R.string.action_settings_title,
    navPath = "actions", registerNavPath = false,
    settings = listOf(
        userSettingToggleDataStore(
            title = R.string.action_settings_show_top_bar_icons_background,
            subtitle = R.string.action_settings_show_top_bar_icons_background_subtitle,
            setting = ShowTopBarIconsBackgroundSetting
        ),

        userSettingNavigationItem(
            title = R.string.action_editor_title,
            subtitle = R.string.action_editor_subtitle,
            style = NavigationItemStyle.Misc,
            navigateTo = "actions"
        )
    )
)

@Preview(showBackground = true)
@Composable
fun ActionEditorScreen(navController: NavHostController = rememberNavController()) {
    val palette = iosPalette()
    val backdrop = rememberLayerBackdrop()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val topBarHeight = statusTop + 56.dp

    CompositionLocalProvider(
        LocalIOSSettingsPalette provides palette,
        LocalLiquidGlassBackdrop provides backdrop
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.surface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(palette.surface)
            ) {
                ActionsEditor(
                    contentPadding = PaddingValues(
                        top = topBarHeight + 4.dp,
                        bottom = navBottom + 24.dp,
                        start = 16.dp,
                        end = 16.dp
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.action_settings_title),
                            style = IOSType.LargeTitle,
                            color = palette.onSurface,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                                .clip(IOSCardShape)
                                .background(palette.surfaceContainer, IOSCardShape)
                                .border(0.5.dp, palette.outline, IOSCardShape)
                        ) {
                            CompositionLocalProvider(LocalInsideIOSCard provides true) {
                                SettingToggleDataStore(
                                    title = stringResource(R.string.action_settings_show_top_bar_icons_background),
                                    subtitle = stringResource(R.string.action_settings_show_top_bar_icons_background_subtitle),
                                    setting = ShowTopBarIconsBackgroundSetting
                                )
                            }
                        }
                    }
                }
            }

            ProgressiveBlurEdge(
                backdrop = backdrop,
                surfaceColor = palette.surface,
                isTop = true,
                height = topBarHeight + 22.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = statusTop + 6.dp, start = 14.dp, end = 14.dp)
                    .height(44.dp)
            ) {
                IOSFloatingBackButton(
                    navController = navController,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
            }
        }
    }
}