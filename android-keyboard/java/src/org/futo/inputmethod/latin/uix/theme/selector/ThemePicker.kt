package org.futo.inputmethod.latin.uix.theme.selector

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.KeyBgOpacitySetting
import org.futo.inputmethod.latin.uix.KeyBordersSetting
import org.futo.inputmethod.latin.uix.KeyFontSizeSetting
import org.futo.inputmethod.latin.uix.KeyFontWeightSetting
import org.futo.inputmethod.latin.uix.KeyFrostRimSetting
import org.futo.inputmethod.latin.uix.KeyHintsOpacitySetting
import org.futo.inputmethod.latin.uix.KeyHintsSetting
import org.futo.inputmethod.latin.uix.KeyboardBackground
import org.futo.inputmethod.latin.uix.KeyboardBgBlurSetting
import org.futo.inputmethod.latin.uix.KeyboardBgOpacitySetting
import org.futo.inputmethod.latin.uix.KeyboardColorScheme
import org.futo.inputmethod.latin.uix.THEME_KEY
import org.futo.inputmethod.latin.uix.actions.BugInfo
import org.futo.inputmethod.latin.uix.actions.BugViewerState
import org.futo.inputmethod.latin.uix.setSetting
import org.futo.inputmethod.latin.uix.settings.ContinuousSquircle
import org.futo.inputmethod.latin.uix.settings.IOSCardDivider
import org.futo.inputmethod.latin.uix.settings.IOSGroupedCard
import org.futo.inputmethod.latin.uix.settings.IOSType
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.SettingSlider
import org.futo.inputmethod.latin.uix.settings.SettingToggleDataStore
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import kotlin.math.roundToInt
import org.futo.inputmethod.latin.uix.theme.ZipThemes
import org.futo.inputmethod.latin.uix.theme.ThemeOption
import org.futo.inputmethod.latin.uix.theme.ThemeOptionKeys
import org.futo.inputmethod.latin.uix.theme.Typography
import org.futo.inputmethod.latin.uix.theme.UixThemeWrapper
import org.futo.inputmethod.latin.uix.theme.defaultThemeOption
import org.futo.inputmethod.latin.uix.theme.getThemeOption
import org.futo.inputmethod.latin.uix.theme.presets.AMOLEDDarkPurple
import org.futo.inputmethod.latin.uix.theme.presets.ClassicMaterialDark
import org.futo.inputmethod.latin.uix.theme.presets.DefaultLightScheme
import org.futo.inputmethod.latin.uix.theme.presets.DynamicDarkTheme
import org.futo.inputmethod.latin.uix.theme.presets.DynamicLightTheme
import org.futo.inputmethod.latin.uix.theme.presets.DynamicSystemTheme
import org.futo.inputmethod.latin.uix.theme.presets.VoiceInputTheme
import org.futo.inputmethod.updates.openURI

@Composable
fun ThemePreview(theme: ThemeOption, isSelected: Boolean = false, overrideName: String? = null, modifier: Modifier = Modifier, onClick: () -> Unit = { }) {
    if(theme == DynamicSystemTheme) return DynamicThemePreview(isSelected, onClick)

    val context = LocalContext.current
    val colors = remember(theme) { theme.obtainColors(context) }

    return ThemePreview(
        colors = colors,
        name = overrideName ?: stringResource(theme.name),
        loading = false,
        isSelected = isSelected,
        modifier = modifier,
        onClick = onClick
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ThemePreview(colors: KeyboardColorScheme, name: String, loading: Boolean, isSelected: Boolean = false, modifier: Modifier = Modifier, onLongClick: (() -> Unit)? = null, onClick: () -> Unit = { }) {
    val palette = org.futo.inputmethod.latin.uix.settings.iosPalette()

    val borderWidth = if (isSelected) 2.5.dp else 0.75.dp
    val borderColor = if (isSelected) palette.accentBlue else palette.outline

    val textColor = colors.onBackground
    val spacebarColor = colors.keyboardContainer
    val actionColor = colors.primary

    val keyboardShape = org.futo.inputmethod.latin.uix.settings.ContinuousSquircle(14.dp)

    val previewModifier = if (LocalInspectionMode.current) {
        modifier.width(172.dp)
    } else {
        modifier
    }

    Box(
        modifier = previewModifier
            .padding(8.dp)
            .height(126.dp)
            .clip(keyboardShape)
            .border(borderWidth, borderColor, keyboardShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        KeyboardBackground(colors, useThumbnail = true)
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = name,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .background(
                        colors.keyboardSurfaceDim.copy(
                            alpha = if (colors.extended.advancedThemeOptions.thumbnailImage == null) 0.92f else 0.45f
                        )
                    )
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                color = textColor,
                style = org.futo.inputmethod.latin.uix.settings.IOSType.Caption
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.52f)
                        .height(18.dp)
                        .align(Alignment.BottomCenter),
                    color = spacebarColor,
                    shape = RoundedCornerShape(6.dp)
                ) { }

                Surface(
                    modifier = Modifier
                        .width(24.dp)
                        .height(18.dp)
                        .align(Alignment.BottomEnd)
                        .padding(0.dp, 1.dp),
                    color = actionColor,
                    shape = RoundedCornerShape(6.dp)
                ) { }
            }
        }
    }
}


@Composable
fun ZipThemePreview(name: ZipThemes.ThemeFileName, isSelected: Boolean, modifier: Modifier, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
    val context = LocalContext.current

    val loading = remember { mutableStateOf(true) }
    val scheme = remember { mutableStateOf<KeyboardColorScheme>(defaultThemeOption(context).obtainColors(context)) }

    LaunchedEffect(name) {
        loading.value = true
        scheme.value = defaultThemeOption(context).obtainColors(context)
        withContext(Dispatchers.Default) {
            try {
                scheme.value = ZipThemes.loadSchemeThumb(context, name)
            }catch(e: Exception) {
                BugViewerState.pushBug(BugInfo(
                    name = "Unable to load thumbnail for $name",
                    details = e.toString(),
                ))
            }
        }
        loading.value = false
    }

    ThemePreview(
        colors = scheme.value,
        name = scheme.value.extended.advancedThemeOptions.themeName ?: stringResource(R.string.theme_custom_named, name.name),
        loading = loading.value,
        isSelected = isSelected,
        modifier = modifier,
        onLongClick = onLongClick,
        onClick = onClick,
    )
}

// Special case to demonstrate the light and dark mode
@Preview
@Composable
fun DynamicThemePreview(isSelected: Boolean = false, onClick: () -> Unit = { }) {
    Box {
        ThemePreview(
            DynamicLightTheme,
            isSelected = isSelected,
            onClick = onClick,
            overrideName = stringResource(DynamicSystemTheme.name),
            modifier = Modifier.clip(GenericShape { size, _ ->
                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.66f, 0f)
                    lineTo(size.width * 0.33f, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                addPath(path)
            })
        )
        ThemePreview(
            DynamicDarkTheme,
            isSelected = isSelected,
            onClick = onClick,
            overrideName = stringResource(DynamicSystemTheme.name),
            modifier = Modifier.clip(GenericShape { size, _ ->
                val path = Path().apply {
                    moveTo(size.width * 0.66f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    lineTo(size.width * 0.33f, size.height)
                    close()
                }
                addPath(path)
            })
        )
    }
}

@Composable
fun AddCustomThemeButton(short: Boolean = false, onClick: () -> Unit = { }) {
    val currColors = MaterialTheme.colorScheme

    val keyboardShape = RoundedCornerShape(8.dp)

    Surface(
        modifier = Modifier
            .padding(12.dp)
            .width(172.dp)
            .height(if(short) 64.dp else 128.dp ),
        onClick = { onClick() },
        color = currColors.surfaceVariant,
        shape = keyboardShape
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Icon(
                Icons.Default.Add,
                contentDescription = stringResource(R.string.theme_settings_add_new_theme),
                modifier = Modifier
                    .size(if(short) 32.dp else 48.dp)
                    .align(Alignment.Center)
            )
        }
    }
}

@Composable
fun VisitThemeStoreButton(short: Boolean = false) {
    val context = LocalContext.current
    val currColors = MaterialTheme.colorScheme

    val keyboardShape = RoundedCornerShape(8.dp)

    Surface(
        modifier = Modifier
            .padding(12.dp)
            .width(172.dp)
            .height(if(short) 64.dp else 128.dp ),
        onClick = {
            context.openURI("https://keyboard.futo.tech/themes", true)
        },
        color = currColors.surfaceVariant,
        shape = keyboardShape
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Icon(
                painterResource(R.drawable.compass),
                contentDescription = stringResource(R.string.theme_settings_visit_theme_store),
                modifier = Modifier
                    .size(if(short) 32.dp else 48.dp)
                    .align(Alignment.Center)
            )
        }
    }
}

@Composable
fun ThemePicker(
    onDeleteCustomTheme: (String) -> Unit,
    onCustomTheme: () -> Unit,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(0.dp),
    header: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current

    val currentTheme = useDataStore(THEME_KEY.key, "").value.trimEnd('_')

    val isInspecting = LocalInspectionMode.current
    val availableThemeOptions = remember {
        ThemeOptionKeys.mapNotNull { key ->
            getThemeOption(context, key)?.let { Pair(key, it) }
        }.filter {
            it.second.available(context)
        }.filter {
            when (isInspecting) {
                true -> !it.second.dynamic
                else -> true
            }
        }
    }

    val originalDirection = LocalLayoutDirection.current
    val lifecycle = LocalLifecycleOwner.current

    Column {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            LazyVerticalGrid(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                contentPadding = contentPadding,
                columns = GridCells.Adaptive(minSize = 160.dp),
                horizontalArrangement = if (LocalLayoutDirection.current == LayoutDirection.Rtl) {
                    Arrangement.End
                } else {
                    Arrangement.Start
                }
            ) {
                if (header != null) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        CompositionLocalProvider(LocalLayoutDirection provides originalDirection) {
                            header()
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    CompositionLocalProvider(LocalLayoutDirection provides originalDirection) {
                        ScreenTitle(stringResource(R.string.theme_settings_default_themes))
                    }
                }

                items(availableThemeOptions.size) {
                    val themeOption = availableThemeOptions[it].second

                    ThemePreview(themeOption, isSelected = themeOption.key == currentTheme) {
                        lifecycle.lifecycleScope.launch {
                            context.setSetting(THEME_KEY, themeOption.key)
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    if (ZipThemes.ThemeFileName.fromSetting(currentTheme) == null) {
                        CompositionLocalProvider(LocalLayoutDirection provides originalDirection) {
                            Column {
                                org.futo.inputmethod.latin.uix.settings.IOSGroupedCard(
                                    modifier = Modifier.padding(top = 12.dp)
                                ) {
                                    SettingToggleDataStore(
                                        title = stringResource(R.string.theme_settings_key_borders),
                                        setting = KeyBordersSetting
                                    )
                                }

                                org.futo.inputmethod.latin.uix.settings.IOSGroupedCard(
                                    title = stringResource(R.string.theme_settings_glass_section),
                                    modifier = Modifier.padding(top = 16.dp)
                                ) {
                                    SettingSlider(
                                        title = stringResource(R.string.theme_settings_bg_opacity),
                                        setting = KeyboardBgOpacitySetting,
                                        range = 0.0f..1.0f,
                                        hardRange = 0.0f..1.0f,
                                        transform = { (it * 100f).toInt() / 100f },
                                        indicator = { "${(it * 100f).toInt()}%" }
                                    )
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                        IOSCardDivider(insetStart = 16.dp)
                                        SettingSlider(
                                            title = stringResource(R.string.theme_settings_bg_blur),
                                            setting = KeyboardBgBlurSetting,
                                            range = 0.0f..1.0f,
                                            hardRange = 0.0f..1.0f,
                                            transform = { (it * 100f).toInt() / 100f },
                                            indicator = { "${(it * 100f).toInt()}%" }
                                        )
                                    }
                                    IOSCardDivider(insetStart = 16.dp)
                                    SettingSlider(
                                        title = stringResource(R.string.theme_settings_key_opacity),
                                        setting = KeyBgOpacitySetting,
                                        range = 0.0f..1.0f,
                                        hardRange = 0.0f..1.0f,
                                        transform = { (it * 100f).toInt() / 100f },
                                        indicator = { "${(it * 100f).toInt()}%" }
                                    )
                                    IOSCardDivider(insetStart = 16.dp)
                                    SettingSlider(
                                        title = stringResource(R.string.theme_settings_key_frost_rim),
                                        setting = KeyFrostRimSetting,
                                        range = 0.0f..1.0f,
                                        hardRange = 0.0f..1.0f,
                                        transform = { (it * 100f).toInt() / 100f },
                                        indicator = { "${(it * 100f).toInt()}%" }
                                    )
                                    IOSCardDivider(insetStart = 16.dp)
                                    ThemeSegmentedPickerRow(
                                        title = stringResource(R.string.theme_settings_font_weight),
                                        options = listOf(
                                            stringResource(R.string.theme_settings_font_weight_regular),
                                            stringResource(R.string.theme_settings_font_weight_semibold),
                                            stringResource(R.string.theme_settings_font_weight_bold),
                                        ),
                                        selectedIndex = useDataStore(KeyFontWeightSetting).value.coerceIn(0, 2),
                                        onSelect = { idx ->
                                            lifecycle.lifecycleScope.launch {
                                                context.setSetting(KeyFontWeightSetting, idx)
                                            }
                                        }
                                    )
                                    IOSCardDivider(insetStart = 16.dp)
                                    ThemeSegmentedPickerRow(
                                        title = stringResource(R.string.theme_settings_font_size),
                                        options = listOf(
                                            stringResource(R.string.theme_settings_font_size_small),
                                            stringResource(R.string.theme_settings_font_size_regular),
                                            stringResource(R.string.theme_settings_font_size_large),
                                        ),
                                        selectedIndex = useDataStore(KeyFontSizeSetting).value.coerceIn(0, 2),
                                        onSelect = { idx ->
                                            lifecycle.lifecycleScope.launch {
                                                context.setSetting(KeyFontSizeSetting, idx)
                                            }
                                        }
                                    )
                                    IOSCardDivider(insetStart = 16.dp)
                                    SettingToggleDataStore(
                                        title = stringResource(R.string.morekey_settings_show_hints),
                                        subtitle = stringResource(R.string.morekey_settings_show_hints_subtitle),
                                        setting = KeyHintsSetting
                                    )
                                    if (useDataStoreValue(KeyHintsSetting)) {
                                        IOSCardDivider(insetStart = 16.dp)
                                        SettingSlider(
                                            title = stringResource(R.string.morekey_settings_hints_opacity),
                                            setting = KeyHintsOpacitySetting,
                                            range = 0.1f..1.0f,
                                            hardRange = 0.05f..1.0f,
                                            transform = { (it * 100.0f).roundToInt() / 100.0f },
                                            indicator = { "${(it * 100.0f).roundToInt()}%" }
                                        )
                                    }
                                }

                                val iosColors = iosPalette()
                                IOSGroupedCard(
                                    modifier = Modifier.padding(top = 12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                lifecycle.lifecycleScope.launch {
                                                    context.setSetting(KeyboardBgOpacitySetting, KeyboardBgOpacitySetting.default)
                                                    context.setSetting(KeyboardBgBlurSetting, KeyboardBgBlurSetting.default)
                                                    context.setSetting(KeyBgOpacitySetting, KeyBgOpacitySetting.default)
                                                    context.setSetting(KeyFrostRimSetting, KeyFrostRimSetting.default)
                                                    context.setSetting(KeyFontWeightSetting, KeyFontWeightSetting.default)
                                                    context.setSetting(KeyFontSizeSetting, KeyFontSizeSetting.default)
                                                    context.setSetting(KeyHintsOpacitySetting, KeyHintsOpacitySetting.default)
                                                }
                                            }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.theme_settings_glass_reset),
                                            style = IOSType.BodyMedium,
                                            color = iosColors.accentBlue
                                        )
                                    }
                                }

                                val sampleShape = ContinuousSquircle(20.dp)
                                Image(
                                    painter = painterResource(R.drawable.theme_glass_preview_sample),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(sampleShape)
                                        .border(0.5.dp, iosColors.outline, sampleShape)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun ThemeSegmentedPickerRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val palette = iosPalette()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = title,
            style = IOSType.Body,
            color = palette.onSurface
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ContinuousSquircle(11.dp))
                .background(palette.surfaceContainerHigh)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val pillBg = when {
                    selected && palette.isDark -> Color.White.copy(alpha = 0.18f)
                    selected -> palette.surfaceContainer
                    else -> Color.Transparent
                }
                val textColor = if (selected) palette.onSurface else palette.onSurfaceMuted
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(ContinuousSquircle(8.5.dp))
                        .background(pillBg)
                        .then(
                            if (selected) Modifier.border(0.5.dp, palette.outline, ContinuousSquircle(8.5.dp))
                            else Modifier
                        )
                        .clickable { onSelect(index) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = if (selected) IOSType.Footnote.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold) else IOSType.Footnote,
                        color = textColor,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

val ThemeSettingsMenuLite = UserSettingsMenu(
    title = R.string.theme_settings_title,
    navPath = "themes", registerNavPath = false,
    settings = listOf(
        userSettingNavigationItem(
            title = R.string.theme_settings_key_borders,
            style = NavigationItemStyle.Misc,
            navigateTo = "themes"
        ),
        userSettingNavigationItem(
            title = R.string.theme_settings_bg_opacity,
            style = NavigationItemStyle.Misc,
            navigateTo = "themes"
        ),
        userSettingNavigationItem(
            title = R.string.theme_settings_bg_blur,
            style = NavigationItemStyle.Misc,
            navigateTo = "themes"
        ),
        userSettingNavigationItem(
            title = R.string.theme_settings_key_opacity,
            style = NavigationItemStyle.Misc,
            navigateTo = "themes"
        ),
        userSettingNavigationItem(
            title = R.string.theme_settings_key_frost_rim,
            style = NavigationItemStyle.Misc,
            navigateTo = "themes"
        ),
        userSettingNavigationItem(
            title = R.string.morekey_settings_show_hints,
            subtitle = R.string.morekey_settings_show_hints_subtitle,
            style = NavigationItemStyle.Misc,
            navigateTo = "themes"
        ).copy(searchTags = R.string.morekey_settings_show_hints_tags),
        userSettingNavigationItem(
            title = R.string.morekey_settings_hints_opacity,
            style = NavigationItemStyle.Misc,
            navigateTo = "themes"
        ).copy(visibilityCheck = { useDataStoreValue(KeyHintsSetting) }),
        userSettingNavigationItem(
            title = R.string.theme_settings_font_weight,
            style = NavigationItemStyle.Misc,
            navigateTo = "themes"
        ),
        userSettingNavigationItem(
            title = R.string.theme_settings_font_size,
            style = NavigationItemStyle.Misc,
            navigateTo = "themes"
        ),
    )
)

@Preview
@Composable
private fun ThemePickerPreview() {
    Column {
        UixThemeWrapper(VoiceInputTheme.obtainColors(LocalContext.current)) {
            Surface(
                color = MaterialTheme.colorScheme.background
            ) {
                ThemePicker({},{})
            }
        }
        UixThemeWrapper(ClassicMaterialDark.obtainColors(LocalContext.current)) {
            Surface(
                color = MaterialTheme.colorScheme.background
            ) {
                ThemePicker({},{})
            }
        }
        UixThemeWrapper(AMOLEDDarkPurple.obtainColors(LocalContext.current)) {
            Surface(
                color = MaterialTheme.colorScheme.background
            ) {
                ThemePicker({},{})
            }
        }
    }
}