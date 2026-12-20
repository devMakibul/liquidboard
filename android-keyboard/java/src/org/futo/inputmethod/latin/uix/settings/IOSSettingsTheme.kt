package org.futo.inputmethod.latin.uix.settings

import android.app.Activity
import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.shapes.RoundedRectangle
import com.kyant.shapes.RoundedCornerStyle
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.theme.LocalLiquidGlassBackdrop
import org.futo.inputmethod.latin.uix.theme.SfProFonts

data class IOSSettingsPalette(
    val isDark: Boolean,
    val surface: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val outline: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val accentBlue: Color,
    val accentGreen: Color,
    val accentRed: Color,
    val accentOrange: Color,
    val accentPurple: Color,
    val accentTeal: Color,
    val accentIndigo: Color,
    val accentSlate: Color,
    val switchTrackUnchecked: Color,
    val switchBorderUnchecked: Color,
    val glassPillTint: Color,
    val glassSheetTint: Color,
)

private val IOSLightPalette = IOSSettingsPalette(
    isDark = false,
    surface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF2F2F7),
    surfaceContainerHigh = Color(0xFFE5E5EA),
    outline = Color(0xFFC6C6C8),
    onSurface = Color(0xFF000000),
    onSurfaceMuted = Color(0xFF5E5E63),
    accentBlue = Color(0xFF007AFF),
    accentGreen = Color(0xFF34C759),
    accentRed = Color(0xFFFF3B30),
    accentOrange = Color(0xFFFF9500),
    accentPurple = Color(0xFFAF52DE),
    accentTeal = Color(0xFF32ADE6),
    accentIndigo = Color(0xFF5856D6),
    accentSlate = Color(0xFF8E8E93),
    switchTrackUnchecked = Color(0xFFE5E5EA),
    switchBorderUnchecked = Color.Transparent,
    glassPillTint = Color.White.copy(alpha = 0.34f),
    glassSheetTint = Color(0xFFF6F6FA).copy(alpha = 0.82f),
)

private val IOSDarkPalette = IOSSettingsPalette(
    isDark = true,
    surface = Color(0xFF0D0D0F),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF2C2C2E),
    outline = Color(0xFF38383A),
    onSurface = Color(0xFFFFFFFF),
    onSurfaceMuted = Color(0xFF9E9EA6),
    accentBlue = Color(0xFF3B9EFF),
    accentGreen = Color(0xFF30D158),
    accentRed = Color(0xFFFF453A),
    accentOrange = Color(0xFFFF9F0A),
    accentPurple = Color(0xFFBF5AF2),
    accentTeal = Color(0xFF64D2FF),
    accentIndigo = Color(0xFF5E5CE6),
    accentSlate = Color(0xFF8E8E93),
    switchTrackUnchecked = Color(0xFF4A4A50),
    switchBorderUnchecked = Color(0xFF686870),
    glassPillTint = Color(0xFF18181A).copy(alpha = 0.42f),
    glassSheetTint = Color(0xFF1E1E22).copy(alpha = 0.86f),
)

val LocalIOSSettingsPalette = compositionLocalOf { IOSLightPalette }
val LocalInsideIOSCard = compositionLocalOf { false }
val LocalInsideIOSScaffold = compositionLocalOf { false }

@Composable
fun rememberIOSSettingsPalette(): IOSSettingsPalette {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) IOSDarkPalette else IOSLightPalette
}

@Composable
fun iosPalette(): IOSSettingsPalette = rememberIOSSettingsPalette()

fun TextStyle.tabularNums(): TextStyle = copy(fontFeatureSettings = "tnum")

object IOSType {
    val LargeTitle: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.5).sp
        )

    val Title2: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.3).sp
        )

    val Title3: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.2).sp
        )

    val NavTitle: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            letterSpacing = (-0.25).sp
        )

    val Body: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 21.sp,
            letterSpacing = (-0.15).sp
        )

    val BodyMedium: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 21.sp,
            letterSpacing = (-0.15).sp
        )

    val BodySemibold: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 21.sp,
            letterSpacing = (-0.2).sp
        )

    val Subheadline: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            letterSpacing = (-0.05).sp
        )

    val Footnote: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )

    val SectionHeader: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.25.sp
        )

    val Caption: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
}

fun ContinuousSquircle(radius: Dp): Shape =
    RoundedRectangle(radius, RoundedCornerStyle.Continuous)

val IOSCardShape: Shape = ContinuousSquircle(16.dp)
val IOSPillShape: Shape = ContinuousSquircle(999.dp)
val IOSBadgeShape: Shape = ContinuousSquircle(8.dp)
val IOSDialogShape: Shape = ContinuousSquircle(24.dp)

fun Modifier.iosPressBounce(
    interactionSource: MutableInteractionSource,
    scaleDown: Float = 0.96f,
    enabled: Boolean = true
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "iosPressBounce"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.iosGlassSurface(
    backdrop: LayerBackdrop?,
    palette: IOSSettingsPalette,
    shape: Shape = IOSPillShape,
    blurRadius: Dp = 8.dp,
    refractionHeight: Dp = 12.dp,
    refractionAmount: Dp = 24.dp,
    tint: Color = palette.glassPillTint,
    enableLens: Boolean = true,
): Modifier {
    if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return this.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                blur(blurRadius.toPx())
                if (enableLens && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    lens(
                        refractionHeight = refractionHeight.toPx(),
                        refractionAmount = refractionAmount.toPx(),
                        depthEffect = true,
                        chromaticAberration = true
                    )
                }
            },
            highlight = { if (enableLens) Highlight.Default else Highlight.Plain },
            onDrawSurface = { drawRect(tint) }
        )
    }

    val fallbackBg = if (palette.isDark) {
        Color(0xFF1F1F24).copy(alpha = 0.88f)
    } else {
        Color.White.copy(alpha = 0.90f)
    }
    val borderColor = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.outline.copy(alpha = 0.55f)
    return this
        .clip(shape)
        .background(fallbackBg, shape)
        .border(0.75.dp, borderColor, shape)
}

@Composable
fun ProgressiveBlurEdge(
    backdrop: LayerBackdrop?,
    surfaceColor: Color,
    isTop: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 86.dp
) {
    val bands = remember(isTop) {
        if (isTop) {
            listOf(
                Triple(36.dp, 0.0f, 0.30f),
                Triple(20.dp, 0.20f, 0.55f),
                Triple(9.dp, 0.45f, 0.82f),
                Triple(3.dp, 0.72f, 1.0f),
            )
        } else {
            listOf(
                Triple(3.dp, 0.0f, 0.28f),
                Triple(9.dp, 0.18f, 0.55f),
                Triple(20.dp, 0.45f, 0.80f),
                Triple(36.dp, 0.70f, 1.0f),
            )
        }
    }

    val scrimColors = remember(surfaceColor, isTop) {
        if (isTop) {
            listOf(
                surfaceColor.copy(alpha = 0.86f),
                surfaceColor.copy(alpha = 0.48f),
                surfaceColor.copy(alpha = 0.0f)
            )
        } else {
            listOf(
                surfaceColor.copy(alpha = 0.0f),
                surfaceColor.copy(alpha = 0.48f),
                surfaceColor.copy(alpha = 0.88f)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            bands.forEach { (blurRadiusDp, startFrac, endFrac) ->
                val bandModifier = Modifier
                    .fillMaxWidth()
                    .height(height * (endFrac - startFrac))
                    .align(if (isTop) Alignment.TopCenter else Alignment.BottomCenter)
                    .padding(
                        top = if (isTop) height * startFrac else 0.dp,
                        bottom = if (!isTop) height * (1f - endFrac) else 0.dp
                    )
                Box(
                    modifier = bandModifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { RectangleShape },
                        effects = {
                            val r = blurRadiusDp.toPx()
                            blur(r)
                        },
                        highlight = null,
                        shadow = null,
                        onDrawSurface = { drawRect(surfaceColor.copy(alpha = 0.02f)) }
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(colors = scrimColors))
        )
    }
}

@Composable
fun IOSGlassIconButton(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    tint: Color? = null,
    iconRes: Int
) {
    val palette = iosPalette()
    val backdrop = LocalLiquidGlassBackdrop.current
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .iosPressBounce(interactionSource, scaleDown = 0.90f)
            .iosGlassSurface(
                backdrop = backdrop,
                palette = palette,
                shape = CircleShape,
                blurRadius = 10.dp,
                refractionHeight = 10.dp,
                refractionAmount = 18.dp,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint ?: palette.onSurface,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun IOSGlassPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val palette = iosPalette()
    val backdrop = LocalLiquidGlassBackdrop.current
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .iosPressBounce(interactionSource, scaleDown = 0.94f)
            .iosGlassSurface(
                backdrop = backdrop,
                palette = palette,
                shape = IOSPillShape,
                blurRadius = 10.dp,
                refractionHeight = 12.dp,
                refractionAmount = 22.dp,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}

@Composable
fun IOSFloatingBackButton(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    IOSGlassIconButton(
        onClick = { navController.navigateUp() },
        contentDescription = "Back",
        modifier = modifier,
        iconRes = R.drawable.sf_chevron_left
    )
}

@Composable
fun IOSBadgeIcon(
    iconRes: Int,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    iconTint: Color = Color.White,
    size: Dp = 30.dp,
    iconSize: Dp = 17.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(IOSBadgeShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun IOSSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val palette = iosPalette()
    Text(
        text = title.uppercase(),
        style = IOSType.SectionHeader,
        color = palette.onSurfaceMuted,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 30.dp, end = 24.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
fun IOSSectionFooter(
    text: String,
    modifier: Modifier = Modifier
) {
    val palette = iosPalette()
    Text(
        text = text,
        style = IOSType.Footnote,
        color = palette.onSurfaceMuted,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 30.dp, end = 24.dp, top = 6.dp, bottom = 8.dp)
    )
}

@Composable
fun IOSCardDivider(
    insetStart: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    val palette = iosPalette()
    HorizontalDivider(
        modifier = modifier.padding(start = insetStart),
        thickness = 0.5.dp,
        color = palette.outline.copy(alpha = if (palette.isDark) 0.9f else 0.7f)
    )
}

/**
 * Container card matching iOS 26 inset grouped style: 16.dp continuous squircle,
 * surfaceContainer fill, and crisp 0.5.dp hairline border.
 */
@Composable
fun IOSGroupedCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = iosPalette()
    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            IOSSectionHeader(title)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(IOSCardShape)
                .background(palette.surfaceContainer, IOSCardShape)
                .border(0.5.dp, palette.outline, IOSCardShape)
        ) {
            CompositionLocalProvider(LocalInsideIOSCard provides true) {
                content()
            }
        }
        if (!footer.isNullOrBlank()) {
            IOSSectionFooter(footer)
        }
    }
}

/**
 * Primary iOS pill action button (minimum 50.dp height per design.md).
 */
@Composable
fun IOSPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = iosPalette().accentBlue,
    contentColor: Color = Color.White,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .iosPressBounce(interactionSource, scaleDown = 0.97f, enabled = enabled)
            .clip(ContinuousSquircle(14.dp))
            .background(if (enabled) containerColor else containerColor.copy(alpha = 0.42f))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = IOSType.BodySemibold,
            color = if (enabled) contentColor else contentColor.copy(alpha = 0.65f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun IOSSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textColor: Color = iosPalette().accentBlue,
) {
    val palette = iosPalette()
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .iosPressBounce(interactionSource, scaleDown = 0.97f, enabled = enabled)
            .clip(ContinuousSquircle(14.dp))
            .background(palette.surfaceContainerHigh.copy(alpha = if (palette.isDark) 0.9f else 0.85f))
            .border(0.5.dp, palette.outline.copy(alpha = 0.6f), ContinuousSquircle(14.dp))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = IOSType.BodySemibold,
            color = if (enabled) textColor else textColor.copy(alpha = 0.45f),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Full-screen iOS 26 Liquid Glass Scaffold with:
 * - Scrollable content wrapped in `.layerBackdrop(backdrop).background(palette.surface)`
 * - Sibling floating top ProgressiveBlurEdge + floating circular Back button + collapsing title
 * - Sibling optional floating top-right action slot
 * - Sibling optional floating bottom bar + bottom ProgressiveBlurEdge
 */
@Composable
fun IOSSettingsScaffold(
    title: String,
    navController: NavHostController? = null,
    showBack: Boolean = true,
    scrollState: ScrollState = rememberScrollState(),
    topEndAction: (@Composable RowScope.() -> Unit)? = null,
    bottomOverlay: (@Composable BoxScope.(Dp) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    IOSSettingsScaffoldImpl(
        title = title,
        navController = navController,
        showBack = showBack,
        isLazy = false,
        scrollState = scrollState,
        lazyListState = rememberLazyListState(),
        topEndAction = topEndAction,
        bottomOverlay = bottomOverlay,
        scrollContent = content,
        lazyContent = null
    )
}

@Composable
fun IOSLazySettingsScaffold(
    title: String,
    navController: NavHostController? = null,
    showBack: Boolean = true,
    lazyListState: LazyListState = rememberLazyListState(),
    topEndAction: (@Composable RowScope.() -> Unit)? = null,
    bottomOverlay: (@Composable BoxScope.(Dp) -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    IOSSettingsScaffoldImpl(
        title = title,
        navController = navController,
        showBack = showBack,
        isLazy = true,
        scrollState = rememberScrollState(),
        lazyListState = lazyListState,
        topEndAction = topEndAction,
        bottomOverlay = bottomOverlay,
        scrollContent = null,
        lazyContent = content
    )
}

@Composable
private fun IOSSettingsScaffoldImpl(
    title: String,
    navController: NavHostController? = null,
    showBack: Boolean = true,
    isLazy: Boolean = false,
    scrollState: ScrollState = rememberScrollState(),
    lazyListState: LazyListState = rememberLazyListState(),
    topEndAction: (@Composable RowScope.() -> Unit)? = null,
    bottomOverlay: (@Composable BoxScope.(Dp) -> Unit)? = null,
    scrollContent: (@Composable ColumnScope.() -> Unit)? = null,
    lazyContent: (LazyListScope.() -> Unit)? = null
) {
    val palette = iosPalette()
    val backdrop = rememberLayerBackdrop()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val bottomInset = maxOf(navBottom, imeBottom)

    val topBarHeight = statusTop + 56.dp
    val bottomReserve = if (bottomOverlay != null) bottomInset + 84.dp else bottomInset + 28.dp

    val showCompactHeaderTitle by remember(isLazy) {
        derivedStateOf {
            if (!title.isNotBlank()) false
            else if (isLazy) {
                lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 80
            } else {
                scrollState.value > 80
            }
        }
    }

    CompositionLocalProvider(
        LocalIOSSettingsPalette provides palette,
        LocalLiquidGlassBackdrop provides backdrop,
        LocalInsideIOSScaffold provides true
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.surface)
        ) {
            // 1. Scrollable content captured into backdrop (never provide LocalLiquidGlassBackdrop inside)
            CompositionLocalProvider(LocalLiquidGlassBackdrop provides null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                        .background(palette.surface)
                ) {
                if (isLazy && lazyContent != null) {
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = topBarHeight + 4.dp,
                            bottom = bottomReserve
                        )
                    ) {
                        if (title.isNotBlank()) {
                            item(key = "__ios_large_title__") {
                                Text(
                                    text = title,
                                    style = IOSType.LargeTitle,
                                    color = palette.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp)
                                )
                            }
                        }
                        lazyContent()
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(
                                top = topBarHeight + 4.dp,
                                bottom = bottomReserve
                            )
                    ) {
                        if (title.isNotBlank()) {
                            Text(
                                text = title,
                                style = IOSType.LargeTitle,
                                color = palette.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp)
                            )
                        }
                        scrollContent?.invoke(this)
                    }
                }
            }
            }

            // 2. Sibling Top Progressive Blur Edge
            ProgressiveBlurEdge(
                backdrop = backdrop,
                surfaceColor = palette.surface,
                isTop = true,
                height = topBarHeight + 22.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // 3. Sibling Floating Top Controls (Back capsule, collapsed title pill, top-end actions)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = statusTop + 6.dp, start = 14.dp, end = 14.dp)
                    .height(44.dp)
            ) {
                if (showBack && navController != null) {
                    IOSFloatingBackButton(
                        navController = navController,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                }

                AnimatedVisibility(
                    visible = showCompactHeaderTitle,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(150)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 56.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .iosGlassSurface(
                                backdrop = backdrop,
                                palette = palette,
                                shape = IOSPillShape,
                                blurRadius = 10.dp,
                                refractionHeight = 8.dp,
                                refractionAmount = 16.dp
                            )
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = IOSType.NavTitle,
                            color = palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (topEndAction != null) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = topEndAction
                    )
                }
            }

            // 4. Optional Bottom Progressive Blur + Overlay
            if (bottomOverlay != null) {
                ProgressiveBlurEdge(
                    backdrop = backdrop,
                    surfaceColor = palette.surface,
                    isTop = false,
                    height = bottomInset + 96.dp,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    bottomOverlay(bottomInset)
                }
            }
        }
    }
}

/**
 * Centered iOS frosted Liquid Glass Alert Dialog with hardware window blur on API 31+
 * and stacked/side-by-side 50.dp hairline-separated action buttons.
 */
@Composable
fun IOSAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    body: (@Composable () -> Unit)? = null,
    bodyText: String? = null,
    iconRes: Int? = null,
    iconTint: Color? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    confirmDestructive: Boolean = false,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val palette = iosPalette()
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val windowProvider = LocalView.current.parent as? DialogWindowProvider
        LaunchedEffect(windowProvider) {
            windowProvider?.window?.let { window ->
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                window.setDimAmount(if (palette.isDark) 0.50f else 0.30f)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    window.attributes = window.attributes.apply {
                        blurBehindRadius = 48
                    }
                }
            }
        }

        val borderColor = if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.8f)
        Surface(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(min = 270.dp, max = 360.dp),
            shape = IOSDialogShape,
            color = palette.glassSheetTint,
            contentColor = palette.onSurface,
            border = BorderStroke(0.75.dp, borderColor),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (iconRes != null) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            tint = iconTint ?: palette.accentBlue,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                    }

                    Text(
                        text = title,
                        style = IOSType.NavTitle,
                        color = palette.onSurface,
                        textAlign = TextAlign.Center
                    )

                    if (!bodyText.isNullOrBlank()) {
                        Text(
                            text = bodyText,
                            style = IOSType.Subheadline,
                            color = palette.onSurfaceMuted,
                            textAlign = TextAlign.Center
                        )
                    }

                    body?.invoke()
                }

                val hasConfirm = !confirmText.isNullOrBlank() && onConfirm != null
                val hasDismiss = !dismissText.isNullOrBlank()

                if (hasConfirm || hasDismiss) {
                    HorizontalDivider(thickness = 0.5.dp, color = palette.outline)

                    if (hasConfirm && hasDismiss) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clickable { (onDismiss ?: onDismissRequest).invoke() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dismissText!!,
                                    style = IOSType.Body,
                                    color = palette.accentBlue,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(0.5.dp)
                                    .height(50.dp)
                                    .background(palette.outline)
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clickable { onConfirm!!.invoke() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = confirmText!!,
                                    style = IOSType.BodySemibold,
                                    color = if (confirmDestructive) palette.accentRed else palette.accentBlue,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    } else {
                        val singleText = confirmText ?: dismissText ?: ""
                        val singleClick = onConfirm ?: onDismiss ?: onDismissRequest
                        val singleColor = if (hasConfirm && confirmDestructive) palette.accentRed else palette.accentBlue
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clickable { singleClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = singleText,
                                style = IOSType.BodySemibold,
                                color = singleColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

object IOSNavTransitions {
    private val curve = tween<androidx.compose.ui.unit.IntOffset>(
        durationMillis = 280,
        easing = FastOutSlowInEasing
    )
    private val fadeCurve = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)

    val enterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideInHorizontally(animationSpec = curve) { fullWidth -> fullWidth } +
            fadeIn(animationSpec = fadeCurve, initialAlpha = 0.85f)
    }

    val exitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutHorizontally(animationSpec = curve) { fullWidth -> -(fullWidth / 4) } +
            fadeOut(animationSpec = fadeCurve, targetAlpha = 0.72f)
    }

    val popEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideInHorizontally(animationSpec = curve) { fullWidth -> -(fullWidth / 4) } +
            fadeIn(animationSpec = fadeCurve, initialAlpha = 0.72f)
    }

    val popExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutHorizontally(animationSpec = curve) { fullWidth -> fullWidth }
    }

    val predictivePopEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> EnterTransition = {
        slideInHorizontally(animationSpec = curve) { fullWidth -> -(fullWidth / 4) } +
            fadeIn(animationSpec = fadeCurve, initialAlpha = 0.72f)
    }

    val predictivePopExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> ExitTransition = {
        slideOutHorizontally(animationSpec = curve) { fullWidth -> fullWidth }
    }
}
