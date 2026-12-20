package org.futo.inputmethod.latin.uix.settings.pages

import android.view.inputmethod.InputMethodSubtype
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.runBlocking
import org.futo.inputmethod.latin.MultilingualBucketSetting
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.Subtypes
import org.futo.inputmethod.latin.SubtypesSetting
import org.futo.inputmethod.latin.uix.FileKind
import org.futo.inputmethod.latin.uix.KeyboardLayoutPreview
import org.futo.inputmethod.latin.uix.ResourceHelper
import org.futo.inputmethod.latin.uix.getSetting
import org.futo.inputmethod.latin.uix.icon
import org.futo.inputmethod.latin.uix.kindTitle
import org.futo.inputmethod.latin.uix.namePreferenceKeyFor
import org.futo.inputmethod.latin.uix.settings.ContinuousSquircle
import org.futo.inputmethod.latin.uix.settings.IOSAlertDialog
import org.futo.inputmethod.latin.uix.settings.IOSCardDivider
import org.futo.inputmethod.latin.uix.settings.IOSGroupedCard
import org.futo.inputmethod.latin.uix.settings.IOSSettingsScaffold
import org.futo.inputmethod.latin.uix.settings.IOSToggleSwitch
import org.futo.inputmethod.latin.uix.settings.IOSType
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.Route
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.WarningTip
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.uix.settings.pages.modelmanager.openModelImporter
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.uix.theme.UixThemeWrapper
import org.futo.inputmethod.latin.uix.theme.presets.DynamicDarkTheme
import org.futo.inputmethod.latin.utils.Dictionaries
import org.futo.inputmethod.latin.utils.SubtypeLocaleUtils
import org.futo.inputmethod.latin.xlm.ModelPaths
import org.futo.inputmethod.updates.openURI
import java.util.Locale

private val InputMethodSubtype.layoutSetName
    get() = SubtypeLocaleUtils.getKeyboardLayoutSetName(this)

data class LanguageItem(
    val languageName: String,
    val options: LanguageOptions,
    val layouts: List<Pair<InputMethodSubtype, String>>,
    val inMultilingualBucket: Boolean
)

@Composable
fun LanguageConfigurable(
    kind: FileKind,
    selection: String,
    onSelected: () -> Unit
) {
    val palette = iosPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = true) { onSelected() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .defaultMinSize(0.dp, 40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(kind.icon()),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = palette.accentBlue
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                kind.kindTitle(LocalResources.current),
                style = IOSType.Footnote,
                color = palette.onSurfaceMuted
            )
            Text(
                selection,
                style = IOSType.Body,
                color = palette.onSurface
            )
        }
        Icon(
            painterResource(R.drawable.sf_chevron_right),
            contentDescription = null,
            tint = palette.onSurfaceMuted.copy(alpha = 0.65f),
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun LayoutConfigurable(
    name: String,
    active: Boolean,
    onDelete: () -> Unit,
    canDelete: Boolean
) {
    val palette = iosPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp)
            .height(44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            name,
            style = IOSType.Body,
            color = palette.onSurface,
            modifier = Modifier.weight(1f)
        )

        if (canDelete) {
            IconButton(onClick = onDelete) {
                Icon(
                    painterResource(id = R.drawable.trash),
                    contentDescription = null,
                    tint = palette.accentRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ActionableItem(
    icon: Painter,
    text: String,
    color: Color,
    onTrigger: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTrigger)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text,
            style = IOSType.BodyMedium,
            color = color
        )
    }
}

@Composable
fun LanguageSurface(
    item: LanguageItem,
    modifier: Modifier = Modifier,
    onConfigurableSelected: (FileKind) -> Unit,
    onLayoutRemoved: (InputMethodSubtype) -> Unit,
    onLayoutAdditionRequested: () -> Unit,
    onLanguageRemoved: () -> Unit,
    onToggleMultilingualBucket: (Boolean) -> Unit
) {
    val palette = iosPalette()
    IOSGroupedCard(modifier = modifier, title = item.languageName) {
        if (item.options.dictionary == null) {
            WarningTip(stringResource(R.string.language_settings_warning_language_has_no_dict))
        }

        LanguageConfigurable(
            kind = FileKind.VoiceInput,
            selection = item.options.voiceInputModel
                ?: stringResource(R.string.language_settings_resource_none)
        ) { onConfigurableSelected(FileKind.VoiceInput) }
        IOSCardDivider(insetStart = 46.dp)
        LanguageConfigurable(
            kind = FileKind.Dictionary,
            selection = item.options.dictionary
                ?: stringResource(R.string.language_settings_resource_none)
        ) { onConfigurableSelected(FileKind.Dictionary) }
        IOSCardDivider(insetStart = 46.dp)
        LanguageConfigurable(
            kind = FileKind.Transformer,
            selection = item.options.transformerModel
                ?: stringResource(R.string.language_settings_resource_none)
        ) { onConfigurableSelected(FileKind.Transformer) }

        IOSCardDivider(insetStart = 16.dp)
        Text(
            stringResource(R.string.language_settings_layouts_of_this_language).uppercase(),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
            style = IOSType.SectionHeader,
            color = palette.onSurfaceMuted
        )

        item.layouts.forEach {
            LayoutConfigurable(
                name = it.second,
                active = true,
                onDelete = { onLayoutRemoved(it.first) },
                canDelete = (item.layouts.size > 1)
            )
        }

        IOSCardDivider(insetStart = 16.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleMultilingualBucket(!item.inMultilingualBucket) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.language_settings_enable_multilingual_typing_for_this_language),
                modifier = Modifier
                    .weight(1.0f)
                    .padding(end = 12.dp),
                style = IOSType.Subheadline,
                color = palette.onSurface
            )
            IOSToggleSwitch(
                checked = item.inMultilingualBucket,
                enabled = true,
                isDark = palette.isDark,
                onCheckedChange = { onToggleMultilingualBucket(it) }
            )
        }

        IOSCardDivider(insetStart = 16.dp)

        ActionableItem(
            icon = painterResource(id = R.drawable.plus_circle),
            text = stringResource(R.string.language_settings_add_layout_for_this_language),
            color = palette.accentBlue,
            onTrigger = onLayoutAdditionRequested
        )

        IOSCardDivider(insetStart = 16.dp)

        ActionableItem(
            icon = painterResource(id = R.drawable.trash),
            text = stringResource(R.string.language_settings_remove_this_language),
            color = palette.accentRed,
            onTrigger = onLanguageRemoved
        )
    }
}

@Preview
@Composable
fun LanguageSurfacePreview() {
    UixThemeWrapper(colorScheme = DynamicDarkTheme.obtainColors(LocalContext.current)) {
        LanguageSurface(
            item = LanguageItem(
                languageName = "Language Name",
                options = LanguageOptions(
                    "Model Name",
                    "Model Name",
                    "Model Name"
                ),
                layouts = listOf(
                    InputMethodSubtype.InputMethodSubtypeBuilder().build() to "QWERTY",
                    InputMethodSubtype.InputMethodSubtypeBuilder().build() to "Dvorak"
                ),
                inMultilingualBucket = true
            ),
            onLanguageRemoved = { }, onLayoutRemoved = { }, onConfigurableSelected = { },
            onLayoutAdditionRequested = { }, onToggleMultilingualBucket = { })
    }
}

data class LanguageOptions(
    val voiceInputModel: String?,
    val dictionary: String?,
    val transformerModel: String?
)

@Composable
fun ConfirmResourceActionDialog(
    onDismissRequest: () -> Unit,
    onExplore: () -> Unit,
    onDelete: () -> Unit,
    onImport: () -> Unit,
    resourceKind: FileKind,
    isCurrentlySet: Boolean,
    locale: Locale
) {
    val palette = iosPalette()
    val hasBuiltInFallback = if (resourceKind == FileKind.VoiceInput) {
        ResourceHelper.BuiltInVoiceInputFallbacks[locale.language] != null
    } else if (resourceKind == FileKind.Dictionary) {
        Dictionaries.getDictionaryIfExists(LocalContext.current, locale, Dictionaries.DictionaryKind.Any) != null
    } else {
        true
    }

    val message = if (isCurrentlySet) {
        when (resourceKind) {
            FileKind.VoiceInput -> stringResource(R.string.language_settings_resource_voice_input_selected)
            FileKind.Transformer -> stringResource(R.string.language_settings_resource_transformer_selected)
            FileKind.Dictionary -> stringResource(R.string.language_settings_resource_dictionary_selected)
            FileKind.Invalid -> ""
        } + if (!hasBuiltInFallback) {
            "\n\n" + when (resourceKind) {
                FileKind.VoiceInput -> stringResource(R.string.language_settings_resource_voice_input_selected_no_default_warning)
                FileKind.Transformer -> stringResource(R.string.language_settings_resource_transformer_selected_no_default_warning)
                FileKind.Dictionary -> stringResource(R.string.language_settings_resource_dictionary_selected_no_default_warning)
                FileKind.Invalid -> ""
            }
        } else ""
    } else {
        when (resourceKind) {
            FileKind.VoiceInput -> stringResource(R.string.language_settings_resource_voice_input_selected_unset)
            FileKind.Transformer -> stringResource(R.string.language_settings_resource_transformer_selected_unset)
            FileKind.Dictionary -> stringResource(R.string.language_settings_resource_dictionary_selected_unset)
            FileKind.Invalid -> ""
        }
    }

    IOSAlertDialog(
        onDismissRequest = onDismissRequest,
        title = "${locale.displayLanguage} - ${resourceKind.kindTitle(LocalResources.current)}",
        bodyText = message,
        iconRes = resourceKind.icon(),
        iconTint = palette.accentBlue,
        confirmText = if (isCurrentlySet) {
            stringResource(R.string.language_settings_resource_replace_button)
        } else {
            stringResource(R.string.language_settings_resource_import_file_button)
        },
        onConfirm = onImport,
        dismissText = if (isCurrentlySet) {
            if (hasBuiltInFallback) stringResource(R.string.language_settings_resource_revert_to_default_button)
            else stringResource(R.string.language_settings_resource_remove_button)
        } else {
            stringResource(R.string.language_settings_resource_explore_online_button)
        },
        onDismiss = if (isCurrentlySet) onDelete else onExplore
    )
}

@Composable
fun ConfirmDeleteLanguageDialog(
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit,
    locale: Locale
) {
    IOSAlertDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.language_settings_remove_language_title, locale.displayLanguage),
        bodyText = stringResource(R.string.language_settings_remove_language_body, locale.displayLanguage),
        iconRes = R.drawable.trash,
        iconTint = iosPalette().accentRed,
        confirmText = stringResource(R.string.language_settings_remove_language_remove_button),
        onConfirm = onDelete,
        confirmDestructive = true,
        dismissText = stringResource(R.string.language_settings_remove_language_cancel_button),
        onDismiss = onDismissRequest
    )
}

data class DeleteInfo(
    val locale: Locale,
    val kind: FileKind
)

val LanguageSettingsTop = listOf(
    userSettingNavigationItem(
        title = R.string.language_settings_add_language_button,
        style = NavigationItemStyle.HomePrimary,
        navigateTo = "addLanguage",
        icon = R.drawable.plus_circle
    )
)

val LanguageSettingsBottom = listOf(
    userSettingNavigationItem(
        title = R.string.language_settings_import_resource_from_file,
        style = NavigationItemStyle.Misc,
        navigate = { nav -> openModelImporter(nav.context) },
    ),
    userSettingNavigationItem(
        title = R.string.language_settings_explore_voice_input_models_online,
        style = NavigationItemStyle.ExternalLink,
        navigate = { nav ->
            nav.context.openURI(FileKind.VoiceInput.getAddonUrlForLocale(null), true)
        },
    ),
    userSettingNavigationItem(
        title = R.string.language_settings_explore_dictionaries_online,
        style = NavigationItemStyle.ExternalLink,
        navigate = { nav ->
            nav.context.openURI(FileKind.Dictionary.getAddonUrlForLocale(null), true)
        },
    ),
    userSettingNavigationItem(
        title = R.string.language_settings_explore_transformers_online,
        style = NavigationItemStyle.ExternalLink,
        navigate = { nav ->
            nav.context.openURI(FileKind.Transformer.getAddonUrlForLocale(null), true)
        },
    )
)

val LanguageSettingsLite = UserSettingsMenu(
    title = R.string.language_settings_title,
    navPath = "languages", registerNavPath = false,
    settings = LanguageSettingsTop + listOf(
        userSettingNavigationItem(
            title = R.string.language_settings_manage_languages_title,
            subtitle = R.string.language_settings_manage_languages_subtitle,
            navigateTo = "languages",
            style = NavigationItemStyle.Misc
        )
    ) + LanguageSettingsBottom
)

@Preview(showBackground = true)
@Composable
fun LanguagesScreen(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val inputMethods = useDataStoreValue(SubtypesSetting)
    val inputMethodList = remember(inputMethods) {
        Subtypes.layoutsMappedByLanguage(inputMethods)
    }
    val inputMethodKeys = remember(inputMethodList) { inputMethodList.keys.toList().sorted() }
    val palette = iosPalette()

    IOSSettingsScaffold(
        title = stringResource(R.string.language_settings_title),
        navController = navController,
        showBack = true
    ) {
        IOSGroupedCard {
            LanguageSettingsTop.forEachIndexed { idx, setting ->
                setting.component()
                if (idx < LanguageSettingsTop.lastIndex) {
                    IOSCardDivider(insetStart = 16.dp)
                }
            }
        }

        if (inputMethodKeys.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            IOSGroupedCard(title = stringResource(R.string.language_settings_added_languages)) {
                inputMethodKeys.forEachIndexed { idx, localeString ->
                    val subtypes = inputMethodList[localeString]!!
                    val name = Subtypes.getName(subtypes.first())
                    val layoutSummary = subtypes.joinToString(", ") {
                        Subtypes.getLayoutName(context, it.layoutSetName)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate(Route.LanguageDetail(localeString))
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                            .defaultMinSize(minHeight = 36.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = name,
                                style = IOSType.Body,
                                color = palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = layoutSummary,
                                style = IOSType.Footnote,
                                color = palette.onSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            painterResource(R.drawable.sf_chevron_right),
                            contentDescription = null,
                            tint = palette.onSurfaceMuted.copy(alpha = 0.65f),
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    if (idx < inputMethodKeys.lastIndex) {
                        IOSCardDivider(insetStart = 16.dp)
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        IOSGroupedCard(title = stringResource(R.string.language_settings_other_options)) {
            LanguageSettingsBottom.forEachIndexed { idx, setting ->
                setting.component()
                if (idx < LanguageSettingsBottom.lastIndex) {
                    IOSCardDivider(insetStart = 16.dp)
                }
            }
        }
    }
}

@Composable
fun LanguageDetailScreen(
    navController: NavHostController,
    localeString: String
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val palette = iosPalette()
    val deleteDialogInfo: MutableState<DeleteInfo?> = remember { mutableStateOf(null) }
    val showDeleteLanguageDialog = remember { mutableStateOf(false) }

    val inputMethods = useDataStoreValue(SubtypesSetting)
    val inputMethodList = remember(inputMethods) {
        Subtypes.layoutsMappedByLanguage(inputMethods)
    }
    val multilingualBucket = useDataStore(MultilingualBucketSetting)
    val subtypes = inputMethodList[localeString]

    if (subtypes.isNullOrEmpty()) {
        LaunchedEffect(Unit) {
            navController.navigateUp()
        }
        return
    }

    val locale = remember(localeString) { Subtypes.getLocale(localeString) }
    val name = remember(subtypes) { Subtypes.getName(subtypes.first()) }

    val voiceInputModelName = ResourceHelper.tryFindingVoiceInputModelForLocale(
        context,
        locale
    )?.name?.let { stringResource(it) }

    val dictionaryName = runBlocking {
        ResourceHelper.findKeyForLocaleAndKind(context, locale, FileKind.Dictionary)
    }?.let {
        runBlocking {
            context.getSetting(FileKind.Dictionary.namePreferenceKeyFor(it), "Dictionary")
        } + " " + resources.getString(R.string.language_settings_resource_imported_indicator)
    } ?: if (Dictionaries.getDictionaryIfExists(context, locale, Dictionaries.DictionaryKind.Any) != null) {
        resources.getString(R.string.language_settings_resource_builtin_dictionary_name)
    } else {
        null
    }

    val transformerName =
        runBlocking { ModelPaths.getModelOptions(context) }.get(locale.language)?.let {
            it.loadDetails()?.let { details ->
                details.name + if (details.isUnsupported()) (" " + resources.getString(R.string.language_settings_resource_unsupported_indicator)) else ""
            }
        }

    if (deleteDialogInfo.value != null) {
        val info = deleteDialogInfo.value!!
        ConfirmResourceActionDialog(
            onDismissRequest = { deleteDialogInfo.value = null },
            onExplore = {
                context.openURI(info.kind.getAddonUrlForLocale(info.locale), true)
                deleteDialogInfo.value = null
            },
            onDelete = {
                ResourceHelper.deleteResourceForLanguage(context, info.kind, info.locale)
                deleteDialogInfo.value = null
            },
            onImport = {
                openModelImporter(context)
                deleteDialogInfo.value = null
            },
            resourceKind = info.kind,
            locale = info.locale,
            isCurrentlySet = runBlocking {
                ResourceHelper.findFileForKind(context, info.locale, info.kind)?.exists() == true
            }
        )
    } else if (showDeleteLanguageDialog.value) {
        ConfirmDeleteLanguageDialog(
            locale = locale,
            onDelete = {
                showDeleteLanguageDialog.value = false
                subtypes.forEach { Subtypes.removeLanguage(context, it) }
                if (multilingualBucket.value.contains(localeString)) {
                    multilingualBucket.value.toMutableSet().apply {
                        remove(localeString)
                        multilingualBucket.setValue(this)
                    }
                }
                navController.navigateUp()
            },
            onDismissRequest = {
                showDeleteLanguageDialog.value = false
            }
        )
    }

    val inMultilingualBucket = multilingualBucket.value.contains(localeString)

    IOSSettingsScaffold(
        title = name,
        navController = navController,
        showBack = true
    ) {
        if (dictionaryName == null) {
            WarningTip(stringResource(R.string.language_settings_warning_language_has_no_dict))
            Spacer(Modifier.height(6.dp))
        }

        // Section 1: Keyboard Layouts + Add Layout right below previews
        IOSGroupedCard(title = stringResource(R.string.language_settings_layouts_of_this_language)) {
            val cardShape = ContinuousSquircle(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                subtypes.forEach { subtype ->
                    val layoutSetName = subtype.layoutSetName
                    val layoutLabel = Subtypes.getLayoutName(context, layoutSetName)
                    val isCustom = layoutSetName.startsWith("custom")
                    Column(
                        modifier = Modifier
                            .clip(cardShape)
                            .background(palette.surfaceContainerHigh, cardShape)
                            .border(0.5.dp, palette.outline, cardShape)
                            .clickable(enabled = isCustom) {
                                val i = layoutSetName.substring("custom".length).toIntOrNull()
                                if (i != null) navController.navigate(Route.DevLayoutEdit(i))
                            }
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        KeyboardLayoutPreview(
                            id = layoutSetName,
                            width = 164.dp,
                            locale = locale
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.width(164.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = layoutLabel,
                                style = IOSType.Footnote,
                                color = palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (subtypes.size > 1) {
                                IconButton(
                                    onClick = {
                                        if (isCustom) {
                                            val i = layoutSetName.substring("custom".length).toIntOrNull()
                                            if (i != null) navController.navigate(Route.DevLayoutEdit(i))
                                        } else {
                                            Subtypes.removeLanguage(context, subtype)
                                        }
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        painterResource(id = R.drawable.trash),
                                        contentDescription = null,
                                        tint = palette.accentRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            IOSCardDivider(insetStart = 16.dp)

            ActionableItem(
                icon = painterResource(id = R.drawable.plus_circle),
                text = stringResource(R.string.language_settings_add_layout_for_this_language),
                color = palette.accentBlue,
                onTrigger = { navController.navigate(Route.AddLayout(locale.toLanguageTag())) }
            )
        }

        Spacer(Modifier.height(6.dp))

        // Section 2: Models & Dictionaries
        IOSGroupedCard(title = stringResource(R.string.language_settings_models_and_dictionaries)) {
            LanguageConfigurable(
                kind = FileKind.VoiceInput,
                selection = voiceInputModelName ?: stringResource(R.string.language_settings_resource_none)
            ) {
                deleteDialogInfo.value = DeleteInfo(locale, FileKind.VoiceInput)
            }
            IOSCardDivider(insetStart = 46.dp)
            LanguageConfigurable(
                kind = FileKind.Dictionary,
                selection = dictionaryName ?: stringResource(R.string.language_settings_resource_none)
            ) {
                deleteDialogInfo.value = DeleteInfo(locale, FileKind.Dictionary)
            }
            IOSCardDivider(insetStart = 46.dp)
            LanguageConfigurable(
                kind = FileKind.Transformer,
                selection = transformerName ?: stringResource(R.string.language_settings_resource_none)
            ) {
                if (transformerName != null) {
                    navController.navigate("models")
                } else {
                    deleteDialogInfo.value = DeleteInfo(locale, FileKind.Transformer)
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Section 3: Preferences
        IOSGroupedCard(title = stringResource(R.string.language_settings_preferences)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val newSet = multilingualBucket.value.toMutableSet()
                        if (!inMultilingualBucket) newSet.add(localeString) else newSet.remove(localeString)
                        multilingualBucket.setValue(newSet)
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.language_settings_enable_multilingual_typing_for_this_language),
                    modifier = Modifier
                        .weight(1.0f)
                        .padding(end = 12.dp),
                    style = IOSType.Subheadline,
                    color = palette.onSurface
                )
                IOSToggleSwitch(
                    checked = inMultilingualBucket,
                    enabled = true,
                    isDark = palette.isDark,
                    onCheckedChange = { to ->
                        val newSet = multilingualBucket.value.toMutableSet()
                        if (to) newSet.add(localeString) else newSet.remove(localeString)
                        multilingualBucket.setValue(newSet)
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Bottom: Remove Language
        IOSGroupedCard {
            ActionableItem(
                icon = painterResource(id = R.drawable.trash),
                text = stringResource(R.string.language_settings_remove_this_language),
                color = palette.accentRed,
                onTrigger = { showDeleteLanguageDialog.value = true }
            )
        }
    }
}
