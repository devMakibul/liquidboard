package org.futo.inputmethod.latin.uix.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.kyant.shapes.Capsule
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.SettingsKey
import org.futo.inputmethod.latin.uix.SettingsTextEdit
import org.futo.inputmethod.latin.uix.getSettingBlocking
import kotlin.math.pow

@Composable
fun ScreenTitle(
    title: String,
    showBack: Boolean = false,
    navController: NavHostController? = LocalNavController.current ?: rememberNavController()
) {
    val palette = iosPalette()
    if (showBack) {
        if (LocalInsideIOSScaffold.current) {
            if (title.isNotBlank()) {
                IOSSectionHeader(title)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (navController != null) {
                    IOSFloatingBackButton(navController = navController)
                    Spacer(Modifier.width(12.dp))
                }
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        style = IOSType.Title2,
                        color = palette.onSurface
                    )
                }
            }
        }
    } else if (title.isNotBlank()) {
        IOSSectionHeader(title)
    }
}

@Composable
fun ScreenTitleWithIcon(title: String, painter: Painter) {
    val palette = iosPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 6.dp),
        verticalAlignment = CenterVertically
    ) {
        Icon(
            painter = painter,
            contentDescription = null,
            tint = palette.onSurfaceMuted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title.uppercase(),
            style = IOSType.SectionHeader,
            color = palette.onSurfaceMuted
        )
    }
}

@Composable
@Preview
fun Tip(text: String = "This is an example tip") {
    val palette = iosPalette()
    val tint = palette.accentBlue
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(ContinuousSquircle(14.dp))
            .background(tint.copy(alpha = if (palette.isDark) 0.14f else 0.08f))
            .border(
                0.5.dp,
                tint.copy(alpha = if (palette.isDark) 0.30f else 0.22f),
                ContinuousSquircle(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.help_circle),
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(18.dp)
        )
        Text(
            text = text,
            style = IOSType.Footnote,
            color = palette.onSurface
        )
    }
}

@Composable
@Preview
fun WarningTip(text: String = "This is an example warning") {
    val palette = iosPalette()
    val tint = palette.accentOrange
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(ContinuousSquircle(14.dp))
            .background(tint.copy(alpha = if (palette.isDark) 0.16f else 0.10f))
            .border(
                0.5.dp,
                tint.copy(alpha = if (palette.isDark) 0.34f else 0.28f),
                ContinuousSquircle(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.sf_exclamationmark_triangle),
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(18.dp)
        )
        Text(
            text = text,
            style = IOSType.Footnote,
            color = palette.onSurface
        )
    }
}

@Composable
fun SpacedColumn(
    gap: Dp,
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(gap),
        horizontalAlignment = horizontalAlignment
    ) {
        content()
    }
}

@Composable
fun SettingItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    disabled: Boolean = false,
    subcontent: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
    onSubmenuNavigate: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = iosPalette()
    val insideCard = LocalInsideIOSCard.current
    val interactionSource = remember { MutableInteractionSource() }
    val hasRowClick = (onClick != null && onSubmenuNavigate == null) || onSubmenuNavigate != null

    val outerContainerModifier = if (!insideCard) {
        Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(IOSCardShape)
            .background(palette.surfaceContainer, IOSCardShape)
            .border(0.5.dp, palette.outline, IOSCardShape)
    } else {
        Modifier
    }

    val clickableRowModifier = if (hasRowClick) {
        Modifier.clickable(
            enabled = !disabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                if (!disabled) {
                    (onSubmenuNavigate ?: onClick)?.invoke()
                }
            }
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(outerContainerModifier)
            .defaultMinSize(0.dp, if (compact) 46.dp else 54.dp)
            .then(clickableRowModifier)
            .height(IntrinsicSize.Min),
        verticalAlignment = CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxHeight()
                .padding(vertical = if (compact) 9.dp else 11.dp)
        ) {
            Spacer(Modifier.width(16.dp))

            if (icon != null) {
                Box(
                    modifier = Modifier.align(CenterVertically),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalContentColor provides palette.onSurface) {
                        icon()
                    }
                }
                Spacer(Modifier.width(12.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(CenterVertically)
                    .alpha(if (disabled) 0.48f else 1.0f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = IOSType.Body,
                    color = palette.onSurface
                )

                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = IOSType.Footnote,
                        color = palette.onSurfaceMuted
                    )
                } else if (subcontent != null) {
                    subcontent()
                }
            }

            if (onSubmenuNavigate != null) {
                Spacer(Modifier.width(8.dp))
            }
        }

        if (onSubmenuNavigate != null) {
            VerticalDivider(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .height(28.dp),
                thickness = 0.5.dp,
                color = palette.outline
            )
        } else {
            Spacer(Modifier.width(8.dp))
        }

        Row(
            modifier = Modifier
                .let {
                    if (onSubmenuNavigate != null && onClick != null) {
                        it.clickable(enabled = !disabled) {
                            if (!disabled) onClick()
                        }
                    } else {
                        it
                    }
                }
                .fillMaxHeight()
                .padding(end = 16.dp),
            verticalAlignment = CenterVertically
        ) {
            if (onSubmenuNavigate != null) {
                Spacer(Modifier.width(10.dp))
            }
            Box(
                modifier = Modifier.align(CenterVertically),
                contentAlignment = Alignment.Center
            ) {
                content()
            }
        }
    }
}

@Composable
fun SettingToggleRaw(
    title: String,
    enabled: Boolean,
    setValue: (Boolean) -> Unit,
    subtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
    compact: Boolean = false,
) {
    val palette = iosPalette()
    SettingItem(
        title = title,
        subtitle = subtitle,
        onClick = {
            if (!disabled) {
                setValue(!enabled)
            }
        },
        icon = icon,
        disabled = disabled,
        modifier = Modifier.let {
            if (onSubmenuNavigate == null) {
                it.clearAndSetSemantics {
                    this.text = AnnotatedString("$title. ${subtitle ?: ""}")
                    this.role = Role.Switch
                    this.toggleableState = ToggleableState(enabled)
                }
            } else {
                it
            }
        },
        onSubmenuNavigate = onSubmenuNavigate,
        compact = compact
    ) {
        IOSToggleSwitch(
            checked = enabled,
            enabled = !disabled,
            isDark = palette.isDark,
            onCheckedChange = {
                if (!disabled) {
                    setValue(!enabled)
                }
            }
        )
    }
}

@Composable
fun IOSToggleSwitch(
    checked: Boolean,
    enabled: Boolean,
    isDark: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = iosPalette()
    val trackColor by animateColorAsState(
        targetValue = when {
            checked -> palette.accentGreen
            isDark -> palette.switchTrackUnchecked
            else -> palette.switchTrackUnchecked
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iosSwitchTrack"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.5.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "iosSwitchThumbOffset"
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) 31.dp else 27.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "iosSwitchThumbWidth"
    )
    val thumbStartPadding = if (checked && pressed) thumbOffset - 4.dp else thumbOffset

    val borderModifier = if (!checked && isDark) {
        Modifier.border(1.dp, palette.switchBorderUnchecked, IOSPillShape)
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .size(width = 52.dp, height = 32.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(IOSPillShape)
            .background(trackColor, IOSPillShape)
            .then(borderModifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbStartPadding)
                .size(width = thumbWidth, height = 27.dp)
                .shadow(2.5.dp, IOSPillShape, clip = false)
                .clip(IOSPillShape)
                .background(Color.White)
        )
    }
}

@Composable
fun SettingToggleDataStoreItem(
    title: String,
    dataStoreItem: DataStoreItem<Boolean>,
    subtitle: String? = null,
    disabledSubtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
) {
    val (enabled, setValue) = dataStoreItem

    val effectiveSubtitle = if (!enabled && disabledSubtitle != null) {
        disabledSubtitle
    } else {
        subtitle
    }

    SettingToggleRaw(title, enabled, setValue, effectiveSubtitle, disabled, icon, onSubmenuNavigate)
}

@Composable
fun SettingToggleDataStore(
    title: String,
    setting: SettingsKey<Boolean>,
    subtitle: String? = null,
    disabledSubtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
) {
    key(setting) {
        SettingToggleDataStoreItem(
            title,
            useDataStore(setting),
            subtitle,
            disabledSubtitle,
            disabled,
            icon,
            onSubmenuNavigate
        )
    }
}

@Composable
fun SettingToggleSharedPrefs(
    title: String,
    key: String,
    default: Boolean,
    subtitle: String? = null,
    disabledSubtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
) {
    key(key) {
        SettingToggleDataStoreItem(
            title,
            useSharedPrefsBool(key, default),
            subtitle,
            disabledSubtitle,
            disabled,
            icon,
            onSubmenuNavigate
        )
    }
}

@Composable
fun <T> SettingRadio(
    title: String,
    options: List<T>,
    optionNames: List<String>,
    setting: DataStoreItem<T>,
    modifier: Modifier = Modifier,
    hints: List<@Composable () -> Unit>? = null,
    subcontent: List<@Composable () -> Unit>? = null,
) {
    val palette = iosPalette()
    val insideCard = LocalInsideIOSCard.current

    val rows: @Composable ColumnScope.() -> Unit = {
        options.zip(optionNames).forEachIndexed { i, it ->
            val isSelected = setting.value == it.first
            SettingItem(
                title = it.second,
                onClick = { setting.setValue(it.first) },
                modifier = modifier.clearAndSetSemantics {
                    this.text = AnnotatedString(it.second)
                    this.role = Role.RadioButton
                    this.selected = isSelected
                },
                subcontent = subcontent?.getOrNull(i)
            ) {
                Row(
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    hints?.getOrNull(i)?.invoke()
                    if (isSelected) {
                        Icon(
                            painter = painterResource(R.drawable.sf_checkmark),
                            contentDescription = null,
                            tint = palette.accentBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Spacer(Modifier.size(18.dp))
                    }
                }
            }
            if (i < options.lastIndex) {
                IOSCardDivider(insetStart = 16.dp)
            }
        }
    }

    if (insideCard) {
        if (title.isNotBlank()) {
            IOSSectionHeader(title)
        }
        Column(content = rows)
    } else {
        IOSGroupedCard(title = title.ifBlank { null }, content = rows)
    }
}

@Composable
fun <T : Number> SettingSliderForDataStoreItem(
    title: String,
    item: DataStoreItem<T>,
    default: T,
    range: ClosedFloatingPointRange<Float>,
    transform: (Float) -> T,
    indicator: (T) -> String = { it.toString() },
    hardRange: ClosedFloatingPointRange<Float> = range,
    power: Float = 1.0f,
    subtitle: String? = null,
    steps: Int = 0,
) {
    val palette = iosPalette()
    val insideCard = LocalInsideIOSCard.current
    val (value, setValue) = item

    var virtualValue by remember(value) {
        mutableFloatStateOf(
            value.toFloat().let {
                if (it == Float.POSITIVE_INFINITY || it == Float.NEGATIVE_INFINITY) {
                    if (it > 0) range.endInclusive.pow(1.0f / power) else range.start.pow(1.0f / power)
                } else {
                    it.coerceIn(range).pow(1.0f / power)
                }
            }
        )
    }
    var showNumericDialog by remember { mutableStateOf(false) }

    if (showNumericDialog) {
        val textState = remember(value) {
            val s = value.toString()
            mutableStateOf(s)
        }
        IOSAlertDialog(
            onDismissRequest = { showNumericDialog = false },
            title = title,
            body = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsTextEdit(
                        text = textState,
                        placeholder = default.toString(),
                        autocorrect = false,
                        autofocus = true,
                    )
                }
            },
            confirmText = stringResource(android.R.string.ok),
            onConfirm = {
                val number = textState.value.trim().toFloatOrNull()
                val newValue = if (number != null) {
                    transform(number.coerceIn(hardRange))
                } else {
                    default
                }
                setValue(newValue)
                showNumericDialog = false
            },
            dismissText = stringResource(R.string.payment_screen_already_paid_confirmation_cancel),
            onDismiss = { showNumericDialog = false }
        )
    }

    val sliderContent: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = IOSType.Body,
                    color = palette.onSurface,
                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .clip(ContinuousSquircle(9.dp))
                        .background(palette.surfaceContainerHigh)
                        .border(0.5.dp, palette.outline, ContinuousSquircle(9.dp))
                        .clickable { showNumericDialog = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = indicator(value),
                        style = IOSType.Caption.tabularNums(),
                        color = palette.accentBlue
                    )
                }
            }

            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = IOSType.Footnote,
                    color = palette.onSurfaceMuted
                )
            }

            IOSSlider(
                value = virtualValue,
                onValueChange = {
                    virtualValue = it
                    setValue(transform(it.pow(power)))
                },
                valueRange = range.start.pow(1.0f / power)..range.endInclusive.pow(1.0f / power),
                steps = steps,
                activeColor = palette.accentBlue,
                trackColor = palette.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (insideCard) {
        Column(content = sliderContent)
    } else {
        IOSGroupedCard(
            modifier = Modifier.padding(vertical = 4.dp),
            content = sliderContent
        )
    }
}

@Composable
private fun IOSSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    activeColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    fun snap(rawFraction: Float): Float {
        val clamped = rawFraction.coerceIn(0f, 1f)
        val stepped = if (steps > 0) {
            val segments = steps + 1
            kotlin.math.round(clamped * segments) / segments.toFloat()
        } else {
            clamped
        }
        return valueRange.start + stepped * span
    }

    BoxWithConstraints(
        modifier = modifier
            .height(34.dp)
            .pointerInput(valueRange, steps) {
                detectTapGestures { offset ->
                    val raw = (offset.x / size.width.toFloat().coerceAtLeast(1f))
                    onValueChange(snap(raw))
                }
            }
            .pointerInput(valueRange, steps) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val raw = (change.position.x / size.width.toFloat().coerceAtLeast(1f))
                    onValueChange(snap(raw))
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val thumbSize = 26.dp
        val maxOffset = (maxWidth - thumbSize).coerceAtLeast(0.dp)
        val thumbOffset = maxOffset * fraction

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(IOSPillShape)
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceAtLeast(0.01f))
                    .height(4.dp)
                    .clip(IOSPillShape)
                    .background(activeColor)
            )
        }

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .shadow(4.dp, CircleShape, clip = false)
                .clip(CircleShape)
                .background(Color.White)
                .border(0.5.dp, Color.Black.copy(alpha = 0.08f), CircleShape)
        )
    }
}

@Composable
fun <T : Number> SettingSlider(
    title: String,
    setting: SettingsKey<T>,
    range: ClosedFloatingPointRange<Float>,
    transform: (Float) -> T,
    indicator: (T) -> String = { it.toString() },
    hardRange: ClosedFloatingPointRange<Float> = range,
    power: Float = 1.0f,
    subtitle: String? = null,
    steps: Int = 0
) {
    SettingSliderForDataStoreItem(
        title = title,
        item = useDataStore(setting, blocking = true),
        default = setting.default,
        range = range,
        transform = transform,
        indicator = indicator,
        hardRange = hardRange,
        power = power,
        subtitle = subtitle,
        steps = steps
    )
}

@Composable
fun SettingSliderSharedPrefsInt(
    title: String,
    key: String,
    default: Int,
    range: ClosedFloatingPointRange<Float>,
    transform: (Float) -> Int,
    indicator: (Int) -> String = { it.toString() },
    hardRange: ClosedFloatingPointRange<Float> = range,
    power: Float = 1.0f,
    subtitle: String? = null,
    steps: Int = 0
) {
    SettingSliderForDataStoreItem(
        title = title,
        item = useSharedPrefsInt(key, default),
        default = default,
        range = range,
        transform = transform,
        indicator = indicator,
        hardRange = hardRange,
        power = power,
        subtitle = subtitle,
        steps = steps
    )
}

@Composable
fun ScrollableList(
    modifier: Modifier = Modifier,
    spacing: Dp = 0.dp,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable () -> Unit
) {
    val palette = iosPalette()
    val scrollState = rememberScrollState()
    if (LocalInsideIOSScaffold.current) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(spacing),
            horizontalAlignment = horizontalAlignment
        ) {
            content()
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(spacing),
                horizontalAlignment = horizontalAlignment
            ) {
                content()
            }
        }
    }
}

@Composable
fun SettingListLazy(content: LazyListScope.() -> Unit) {
    val palette = iosPalette()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.surface)
    ) {
        content()
    }
}

enum class NavigationItemStyle {
    HomePrimary,
    HomeSecondary,
    HomeTertiary,
    MiscNoArrow,
    Misc,
    ExternalLink,
    Mail
}

@Composable
fun NavigationItem(
    title: String,
    style: NavigationItemStyle,
    navigate: () -> Unit,
    icon: Painter? = null,
    subtitle: String? = null,
    compact: Boolean = false
) {
    val palette = iosPalette()
    SettingItem(
        title = title,
        subtitle = subtitle,
        onClick = navigate,
        compact = compact,
        icon = icon?.let {
            {
                val badgeBg = when (style) {
                    NavigationItemStyle.HomePrimary -> palette.accentBlue
                    NavigationItemStyle.HomeSecondary -> palette.accentIndigo
                    NavigationItemStyle.HomeTertiary -> palette.accentGreen
                    NavigationItemStyle.MiscNoArrow,
                    NavigationItemStyle.Misc,
                    NavigationItemStyle.ExternalLink,
                    NavigationItemStyle.Mail -> palette.surfaceContainerHigh
                }
                val iconTint = when (style) {
                    NavigationItemStyle.HomePrimary,
                    NavigationItemStyle.HomeSecondary,
                    NavigationItemStyle.HomeTertiary -> Color.White
                    else -> palette.onSurface.copy(alpha = 0.85f)
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(IOSBadgeShape)
                        .background(badgeBg, IOSBadgeShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = it,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    ) {
        when (style) {
            NavigationItemStyle.HomePrimary,
            NavigationItemStyle.HomeSecondary,
            NavigationItemStyle.HomeTertiary,
            NavigationItemStyle.Misc -> Icon(
                painter = painterResource(R.drawable.sf_chevron_right),
                contentDescription = null,
                tint = palette.onSurfaceMuted.copy(alpha = 0.65f),
                modifier = Modifier.size(14.dp)
            )
            NavigationItemStyle.Mail -> Icon(
                painter = painterResource(R.drawable.sf_paperplane_fill),
                contentDescription = null,
                tint = palette.accentBlue,
                modifier = Modifier.size(16.dp)
            )
            NavigationItemStyle.ExternalLink -> Icon(
                painter = painterResource(R.drawable.external_link),
                contentDescription = null,
                tint = palette.accentBlue,
                modifier = Modifier.size(16.dp)
            )
            NavigationItemStyle.MiscNoArrow -> {}
        }
    }
}

@Composable
fun SettingTextField(title: String, placeholder: String, field: SettingsKey<String>) {
    val context = LocalContext.current
    val palette = iosPalette()

    val settingItem = useDataStore(field)
    val textFieldValue = remember {
        mutableStateOf(context.getSettingBlocking(field.key, field.default))
    }

    LaunchedEffect(textFieldValue.value) {
        settingItem.setValue(textFieldValue.value)
    }

    val fieldContent: @Composable ColumnScope.() -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (textFieldValue.value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = IOSType.Body,
                    color = palette.onSurfaceMuted
                )
            }
            BasicTextField(
                value = textFieldValue.value,
                onValueChange = { textFieldValue.value = it },
                textStyle = IOSType.Body.copy(color = palette.onSurface),
                cursorBrush = SolidColor(palette.accentBlue),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (LocalInsideIOSCard.current) {
        if (title.isNotBlank()) IOSSectionHeader(title)
        Column(content = fieldContent)
    } else {
        IOSGroupedCard(title = title.ifBlank { null }, content = fieldContent)
    }
}

@Composable
fun CollapsibleSection(
    title: String,
    modifier: Modifier = Modifier,
    section: @Composable ColumnScope.() -> Unit
) {
    val resources = LocalResources.current
    val palette = iosPalette()
    var expanded by remember { mutableStateOf(false) }

    val innerContent: @Composable ColumnScope.() -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .semantics {
                    stateDescription = resources.getString(
                        if (expanded) R.string.setting_section_expanded
                        else R.string.setting_section_collapsed
                    )
                    role = Role.DropdownList
                },
            verticalAlignment = CenterVertically
        ) {
            Text(
                text = title,
                style = IOSType.Body,
                color = palette.onSurface,
                modifier = Modifier.weight(1.0f)
            )
            Spacer(Modifier.width(12.dp))
            RotatingChevronIcon(expanded, tint = palette.onSurfaceMuted)
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                IOSCardDivider(insetStart = 16.dp)
                section()
            }
        }
    }

    if (LocalInsideIOSCard.current) {
        Column(modifier = modifier, content = innerContent)
    } else {
        IOSGroupedCard(
            modifier = modifier.padding(vertical = 4.dp),
            content = innerContent
        )
    }
}

@Composable
fun <T> DropDownPicker(
    options: List<T>,
    selection: T?,
    onSet: (T) -> Unit,
    getDisplayName: (T) -> String,
    scrollableOptions: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = iosPalette()
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ContinuousSquircle(12.dp))
                .background(palette.surfaceContainerHigh)
                .border(
                    width = if (expanded) 1.dp else 0.5.dp,
                    color = if (expanded) palette.accentBlue else palette.outline,
                    shape = ContinuousSquircle(12.dp)
                )
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .semantics {
                    role = Role.DropdownList
                },
            verticalAlignment = CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selection?.let(getDisplayName) ?: "",
                style = IOSType.Body,
                color = palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Icon(
                painter = painterResource(R.drawable.sf_chevron_down),
                contentDescription = null,
                tint = palette.onSurfaceMuted,
                modifier = Modifier.size(14.dp)
            )
        }

        val menuBg = if (palette.isDark) Color(0xFF26262B) else Color(0xFFFCFCFE)
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = menuBg,
            shape = ContinuousSquircle(16.dp),
            border = BorderStroke(0.5.dp, palette.outline),
            shadowElevation = 14.dp,
            modifier = Modifier.heightIn(max = if (scrollableOptions) 320.dp else 440.dp)
        ) {
            options.forEachIndexed { idx, option ->
                val isSelected = selection == option
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = getDisplayName(option),
                                style = if (isSelected) IOSType.BodySemibold else IOSType.Body,
                                color = if (isSelected) palette.accentBlue else palette.onSurface,
                                modifier = Modifier.weight(1f).padding(end = 12.dp)
                            )
                            if (isSelected) {
                                Icon(
                                    painter = painterResource(R.drawable.sf_checkmark),
                                    contentDescription = null,
                                    tint = palette.accentBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onSet(option)
                        expanded = false
                    }
                )
                if (idx < options.lastIndex) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = palette.outline.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun <T> DropDownPickerSettingItem(
    label: String,
    options: List<T>,
    selection: T?,
    onSet: (T) -> Unit,
    getDisplayName: (T) -> String,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null,
) {
    val palette = iosPalette()
    var expanded by remember { mutableStateOf(false) }

    SettingItem(
        title = label,
        onClick = { expanded = true },
        icon = icon,
        modifier = modifier
    ) {
        Box {
            Row(
                verticalAlignment = CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (selection != null) {
                    Text(
                        text = getDisplayName(selection),
                        style = IOSType.Subheadline,
                        color = palette.onSurfaceMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.widthIn(max = 136.dp)
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.sf_chevron_down),
                    contentDescription = null,
                    tint = palette.onSurfaceMuted.copy(alpha = 0.7f),
                    modifier = Modifier.size(13.dp)
                )
            }

            val menuBg = if (palette.isDark) Color(0xFF26262B) else Color(0xFFFCFCFE)
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = menuBg,
                shape = ContinuousSquircle(16.dp),
                border = BorderStroke(0.5.dp, palette.outline),
                shadowElevation = 14.dp,
                modifier = Modifier.heightIn(max = 360.dp)
            ) {
                options.forEachIndexed { idx, option ->
                    val isSelected = selection == option
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = getDisplayName(option),
                                    style = if (isSelected) IOSType.BodySemibold else IOSType.Body,
                                    color = if (isSelected) palette.accentBlue else palette.onSurface,
                                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                                )
                                if (isSelected) {
                                    Icon(
                                        painter = painterResource(R.drawable.sf_checkmark),
                                        contentDescription = null,
                                        tint = palette.accentBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onClick = {
                            onSet(option)
                            expanded = false
                        }
                    )
                    if (idx < options.lastIndex) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = palette.outline.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RotatingChevronIcon(
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) -180f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "iosChevronRotate"
    )

    Icon(
        painter = painterResource(R.drawable.sf_chevron_down),
        contentDescription = null,
        modifier = modifier
            .size(15.dp)
            .rotate(rotation),
        tint = tint
    )
}

@Composable
fun PrimarySettingToggleDataStoreItem(
    title: String,
    dataStoreItem: DataStoreItem<Boolean>,
) {
    val (enabled, setValue) = dataStoreItem
    val palette = iosPalette()

    IOSGroupedCard(modifier = Modifier.padding(vertical = 8.dp)) {
        SettingToggleRaw(
            title = title,
            enabled = enabled,
            setValue = setValue
        )
    }
}

@Preview
@Composable
fun PreviewPrimarySetting() {
    PrimarySettingToggleDataStoreItem(
        "Enable",
        dataStoreItem = DataStoreItem(false, { })
    )
}
