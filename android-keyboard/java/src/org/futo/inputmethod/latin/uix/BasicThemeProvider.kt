package org.futo.inputmethod.latin.uix

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Build
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable
import android.util.Log
import android.util.TypedValue
import androidx.annotation.ColorInt
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.withClip
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import org.futo.inputmethod.keyboard.Key
import org.futo.inputmethod.keyboard.Keyboard
import org.futo.inputmethod.keyboard.internal.KeyDrawParams
import org.futo.inputmethod.keyboard.internal.KeyboardIconsSet
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.actions.AllActions
import org.futo.inputmethod.latin.uix.actions.AllActionsMap
import org.futo.inputmethod.latin.uix.theme.AdvancedThemeMatcher
import org.futo.inputmethod.latin.uix.theme.IOSGlassKeyDrawable
import org.futo.inputmethod.latin.uix.theme.IOSKeyMagnifierDrawable
import org.futo.inputmethod.latin.uix.theme.IOSMoreKeysPanelDrawable
import org.futo.inputmethod.latin.uix.theme.KeyBackground
import org.futo.inputmethod.latin.uix.theme.LiquidGlassCustomization
import org.futo.inputmethod.latin.uix.theme.LiquidGlassTokens
import org.futo.inputmethod.latin.uix.theme.SfProFonts
import org.futo.inputmethod.v2keyboard.Direction
import org.futo.inputmethod.v2keyboard.KeyVisualStyle

val KeyBordersSetting = SettingsKey(booleanPreferencesKey("keyBorders"), true)
val HiddenKeysSetting = SettingsKey(booleanPreferencesKey("hiddenKeys1"), false)
val KeyHintsSetting   = SettingsKey(booleanPreferencesKey("keyHints"), false)
val KeyHintsOpacitySetting = SettingsKey(floatPreferencesKey("keyHintsOpacity"), 0.5f)
val KeyboardBgOpacitySetting = SettingsKey(floatPreferencesKey("keyboardBgOpacity"), 0.78f)
val KeyboardBgBlurSetting = SettingsKey(floatPreferencesKey("keyboardBgBlur"), 0.55f)
val KeyBgOpacitySetting = SettingsKey(floatPreferencesKey("keyBgOpacity"), 0.50f)
val KeyFrostRimSetting = SettingsKey(floatPreferencesKey("keyFrostRim"), 0.0f)
val KeyFontWeightSetting = SettingsKey(intPreferencesKey("keyFontWeight"), 0)
val KeyFontSizeSetting = SettingsKey(intPreferencesKey("keyFontSize"), 1)

fun<T> Preferences.get(key: SettingsKey<T>): T {
    return this[key.key] ?: key.default
}

class FlickClipDrawable(
    private val background: Drawable,
    private val inner: Drawable,
    private val quarter: Direction?
) : Drawable() {
    private val clipPath = Path()

    override fun onBoundsChange(b: Rect) {
        super.onBoundsChange(b)
        inner.bounds = b
        background.bounds = b

        (inner as? GradientDrawable)?.setSize(b.width(), b.height())
        (background as? GradientDrawable)?.setSize(b.width(), b.height())

        val L = b.left.toFloat()
        val T = b.top.toFloat()
        val R = b.right.toFloat()
        val B = b.bottom.toFloat()

        val CX = b.exactCenterX()
        val CY = b.exactCenterY()

        clipPath.reset()

        if(quarter != null) {
            clipPath.moveTo(CX, CY)
            when (quarter) {
                Direction.NorthWest -> {
                    clipPath.lineTo(CX, T)
                    clipPath.lineTo(L, T)
                    clipPath.lineTo(L, CY)
                }

                Direction.NorthEast -> {
                    clipPath.lineTo(CX, T)
                    clipPath.lineTo(R, T)
                    clipPath.lineTo(R, CY)
                }

                Direction.SouthEast -> {
                    clipPath.lineTo(CX, B)
                    clipPath.lineTo(R, B)
                    clipPath.lineTo(R, CY)
                }

                Direction.SouthWest -> {
                    clipPath.lineTo(CX, B)
                    clipPath.lineTo(L, B)
                    clipPath.lineTo(L, CY)
                }

                Direction.North -> {
                    clipPath.lineTo(L, T)
                    clipPath.lineTo(R, T)
                }

                Direction.West -> {
                    clipPath.lineTo(L, B)
                    clipPath.lineTo(L, T)
                }

                Direction.East -> {
                    clipPath.lineTo(R, B)
                    clipPath.lineTo(R, T)
                }

                Direction.South -> {
                    clipPath.lineTo(L, B)
                    clipPath.lineTo(R, B)
                }
            }
            clipPath.close()
        } else {
            val radius = minOf(bounds.width(), bounds.height()) / 2.0f
            clipPath.addCircle(CX, CY, radius / 1.4f, Path.Direction.CW)
        }
    }

    override fun draw(canvas: Canvas) {
        background.draw(canvas)
        canvas.withClip(clipPath) {
            inner.draw(canvas)
        }
    }

    override fun setAlpha(alpha: Int) {
        inner.alpha = alpha
        background.alpha = alpha
    }

    override fun setColorFilter(cf: ColorFilter?) {
        inner.colorFilter = cf
        background.colorFilter = cf
    }

    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}


class BasicThemeProvider(val context: Context, val colorScheme: KeyboardColorScheme) :
    DynamicThemeProvider {
    override val layers: List<Int> get() = kdcMatcher.layers
    override val keyBorders: Boolean

    override val keyboardColor: Int
    override val actionBarColor: Color
    override val keyColor: Int

    override val keyboardBackground: Drawable
    override val keyBackground: Drawable

    val keyFeedback: KeyBackground

    override val moreKeysTextColor: Int
    override val moreKeysKeyboardBackground: Drawable

    override val displayDpi: Int

    override val hintColor: Int?
    override val keyHintOpacity: Float = context.getSettingBlocking(KeyHintsOpacitySetting).coerceIn(0.05f, 1.0f)

    override var typefaceOverride: Typeface? = null
    override val themeTypeface: Typeface?
    private val isIOSGlass: Boolean = colorScheme.isIOSLiquidGlass
    override val keyFontWeight: Int = context.getSettingBlocking(KeyFontWeightSetting).coerceIn(0, 2)
    override val keyFontSizeScale: Float = when (context.getSettingBlocking(KeyFontSizeSetting)) {
        0 -> 0.88f
        2 -> 1.14f
        else -> 1.0f
    }

    override fun selectKeyTypeface(defaultTypeface: Typeface): Typeface {
        typefaceOverride?.let { return it }
        if (isIOSGlass && colorScheme.extended.advancedThemeOptions.font == null) {
            val weightFace = when (keyFontWeight) {
                1 -> SfProFonts.textSemiboldTypeface ?: SfProFonts.displaySemiboldTypeface
                2 -> SfProFonts.textBoldTypeface ?: SfProFonts.displayBoldTypeface
                else -> SfProFonts.textRegularTypeface ?: SfProFonts.displayRegularTypeface
            }
            return weightFace ?: themeTypeface ?: defaultTypeface
        }
        val base = themeTypeface ?: defaultTypeface
        return when (keyFontWeight) {
            1 -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Typeface.create(base, 600, false)
            } else {
                Typeface.create(base, Typeface.BOLD)
            }
            2 -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Typeface.create(base, 700, false)
            } else {
                Typeface.create(base, Typeface.BOLD)
            }
            else -> super.selectKeyTypeface(defaultTypeface)
        }
    }

    val kdcMatcher = AdvancedThemeMatcher(context, this, colorScheme)
    override fun selectKeyDrawingConfiguration(
        keyboard: Keyboard?,
        params: KeyDrawParams,
        key: Key,
        layer: Int,
    ) = kdcMatcher.matchKeyDrawingConfiguration(keyboard, params, key, layer)

    override fun getPreviewBackground(
        keyboard: Keyboard?,
        key: Key
    ): KeyBackground = kdcMatcher.matchKeyPopup(keyboard, key)?.let {
        if(it.foregroundColor == null) it.copy(foregroundColor = keyFeedback.foregroundColor) else it
    } ?: keyFeedback

    private val colors: HashMap<Int, Int> = HashMap()
    override fun getColor(i: Int): Int? {
        return colors[i]
    }


    private val drawables: HashMap<Int, Drawable> = HashMap()
    override fun getDrawable(i: Int): Drawable? {
        return drawables[i]
    }

    val icons: HashMap<String, Drawable?> = hashMapOf()
    override fun getIcon(iconName: String): Drawable? {
        if(iconName == KeyboardIconsSet.ICON_UNDEFINED) return null

        if(!icons.containsKey(iconName)) {
            Log.e("BasicThemeProvider", "Unknown icon $iconName")
        }

        return icons[iconName]
    }

    val keyStyles: Map<KeyVisualStyle, VisualStyleDescriptor>
    override fun getKeyStyleDescriptor(visualStyle: KeyVisualStyle): VisualStyleDescriptor {
        return keyStyles[visualStyle]!!
    }

    private fun dp(dp: Dp): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.value,
            context.resources.displayMetrics
        );
    }

    private fun coloredRectangle(@ColorInt color: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
        }
    }

    private fun coloredRoundedRectangle(@ColorInt color: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(color)
        }
    }

    private fun coloredOval(@ColorInt color: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            cornerRadius = Float.MAX_VALUE
            setColor(color)
        }
    }

    private fun StateListDrawable.addStateWithHighlightLayerOnPressed(@ColorInt highlight: Int, stateSet: IntArray, drawable: Drawable, cornerRadius: Dp = 8.dp) {
        addState(intArrayOf(android.R.attr.state_pressed) + stateSet, LayerDrawable(
            arrayOf(
                drawable,
                coloredRoundedRectangle(highlight, dp(cornerRadius))
            )
        )
        )
        addState(stateSet, drawable)
    }

    private fun makeVisualStyle(background: Int, foreground: Int, highlight: Int, foregroundPressed: Int, roundedness: Dp): VisualStyleDescriptor {
        val bg = coloredRoundedRectangle(background, dp(roundedness))
        val bgPressed = coloredRoundedRectangle(Color(highlight).compositeOver(Color(background)).toArgb(), dp(roundedness))
        val fgPressed = Color(foregroundPressed).compositeOver(Color(foreground)).toArgb()

        val flickBg = Color(foreground).let {
            it.copy(alpha = it.alpha * 0.92f)
        }.toArgb()
        return VisualStyleDescriptor(
            backgroundDrawable = bg,
            foregroundColor    = foreground,

            backgroundDrawablePressed = bgPressed,
            foregroundColorPressed = fgPressed,

            backgroundDrawableFlicking = buildMap {
                Direction.entries.forEach {
                    put(it, FlickClipDrawable(bgPressed, coloredRoundedRectangle(flickBg, dp(roundedness)), it))
                }
                put(null, bgPressed)
            }
        )
    }

    private fun makeIOSGlassVisualStyle(
        background: Int,
        backgroundPressed: Int,
        foreground: Int,
        foregroundPressed: Int,
        shadowColor: Int,
        specularColor: Int,
        roundedness: Dp
    ): VisualStyleDescriptor {
        val cornerPx = dp(roundedness)
        val hasShadow = (shadowColor ushr 24) > 0
        val hasRim = (specularColor ushr 24) > 0
        val shadowOffsetPx = if (hasShadow) dp(1.dp) else 0f
        val rimWidthPx = if (hasRim) dp(1.dp) else 0f
        val bg = IOSGlassKeyDrawable(background, shadowColor, specularColor, cornerPx, shadowOffsetPx, rimWidthPx, pressed = false)
        val bgPressed = IOSGlassKeyDrawable(backgroundPressed, shadowColor, specularColor, cornerPx, shadowOffsetPx, rimWidthPx, pressed = true)

        val flickBg = Color(foreground).let {
            it.copy(alpha = it.alpha * 0.92f)
        }.toArgb()
        return VisualStyleDescriptor(
            backgroundDrawable = bg,
            foregroundColor = foreground,
            backgroundDrawablePressed = bgPressed,
            foregroundColorPressed = foregroundPressed,
            backgroundDrawableFlicking = buildMap {
                Direction.entries.forEach {
                    put(it, FlickClipDrawable(bgPressed, coloredRoundedRectangle(flickBg, cornerPx), it))
                }
                put(null, bgPressed)
            }
        )
    }

    val expertMode: Boolean
    val showKeyHints: Boolean

    private fun addIcon(iconName: String, drawableIntResId: Int, tint: Int) {
        addIcon(iconName, AppCompatResources.getDrawable(
            context,
            drawableIntResId
        ), tint)
    }

    private fun addIcon(iconName: String, drawable: Drawable?, tint: Int) {
        icons[iconName] = drawable?.apply {
            //setTint(tint) // breaks some stuff, its set anyway before drawing in KeyboardView now ?
        }
    }

    init {
        SfProFonts.init(context.applicationContext)
        val advanced = colorScheme.extended.advancedThemeOptions
        displayDpi = context.resources.displayMetrics.densityDpi

        themeTypeface = advanced.font ?: if (isIOSGlass) SfProFonts.displayRegularTypeface else null

        expertMode = context.getSettingBlocking(HiddenKeysSetting)
        keyBorders = advanced.keyBorders ?: context.getSettingBlocking(KeyBordersSetting)
        showKeyHints = context.getSettingBlocking(KeyHintsSetting)

        val baseHintColor = colorScheme.hintColor ?: colorScheme.onSurfaceVariant
        hintColor = baseHintColor.copy(alpha = baseHintColor.alpha * keyHintOpacity).toArgb()

        val primary = colorScheme.primary.toArgb()
        val secondary = colorScheme.secondary.toArgb()
        val highlight = colorScheme.keyboardContainerPressed.toArgb()
        val highlightForeground = colorScheme.onKeyboardContainerPressed.toArgb()

        val background = colorScheme.surface.toArgb()
        val surface = colorScheme.background.toArgb()
        val outline = colorScheme.outline.toArgb()

        val primaryContainer = colorScheme.primaryContainer.toArgb()
        val onPrimaryContainer = colorScheme.onPrimaryContainer.toArgb()

        val onPrimary = colorScheme.onPrimary.toArgb()
        val onPrimaryThird = colorScheme.onPrimary.copy(alpha = 0.33f).toArgb()
        val onSecondary = colorScheme.onSecondary.toArgb()
        val onBackground = colorScheme.onBackground.toArgb()
        val onBackgroundHalf = colorScheme.onBackground.copy(alpha = 0.5f).toArgb()
        val onBackgroundThird = colorScheme.onBackground.copy(alpha = 0.33f).toArgb()

        val transparent = Color.Transparent.toArgb()
        keyboardColor = colorScheme.keyboardSurface.toArgb()
        actionBarColor = if(keyBorders) {
            colorScheme.keyboardSurface
        } else {
            colorScheme.keyboardSurfaceDim
        }

        val keyColor = if(keyBorders) {
            colorScheme.keyboardContainer.toArgb()
        } else {
            transparent
        }

        this.keyColor = keyColor

        val functionalKeyColor = if(keyBorders) {
            colorScheme.keyboardContainerVariant.toArgb()
        } else {
            transparent
        }

        val onKeyColor = if(keyBorders) {
            colorScheme.onKeyboardContainer.toArgb()
        } else {
            onBackground
        }

        val onKeyColorHalf = Color(onKeyColor).copy(alpha = 0.5f).toArgb()
        val onKeyHintColor = Color(onKeyColor).copy(alpha = keyHintOpacity).toArgb()
        val onKeyColorThird = Color(onKeyColor).copy(alpha = 0.33f).toArgb()

        val enterKeyBackground = if(expertMode) { functionalKeyColor } else { primary }
        val enterKeyForeground = if(expertMode) { onBackgroundThird } else { onPrimary }

        colors[R.styleable.Keyboard_Key_keyTextColor] = onKeyColor
        colors[R.styleable.Keyboard_Key_keyTextInactivatedColor] = onKeyColorHalf
        colors[R.styleable.Keyboard_Key_keyPressedTextColor] = onPrimary
        colors[R.styleable.Keyboard_Key_keyTextShadowColor] = 0
        colors[R.styleable.Keyboard_Key_actionKeyTextColor] = enterKeyForeground
        colors[R.styleable.Keyboard_Key_functionalTextColor] = onKeyColor
        colors[R.styleable.Keyboard_Key_keyHintLetterColor] = onKeyHintColor
        colors[R.styleable.Keyboard_Key_keyHintLabelColor] = onKeyHintColor
        colors[R.styleable.Keyboard_Key_keyShiftedLetterHintInactivatedColor] = onKeyHintColor
        colors[R.styleable.Keyboard_Key_keyShiftedLetterHintActivatedColor] = onKeyHintColor
        colors[R.styleable.MainKeyboardView_languageOnSpacebarTextColor] = onKeyColorHalf
        colors[R.styleable.MainKeyboardView_gestureTrailColor] = primary
        colors[R.styleable.MainKeyboardView_slidingKeyInputPreviewColor] = primary

        addIcon(KeyboardIconsSet.NAME_SHIFT_KEY, R.drawable.sf_shift, onKeyColor)
        addIcon(KeyboardIconsSet.NAME_SHIFT_KEY_SHIFTED, R.drawable.sf_shift_fill, onKeyColor)
        addIcon(KeyboardIconsSet.NAME_SHIFT_KEY_LOCKED, R.drawable.sf_capslock_fill, onKeyColor)
        addIcon(KeyboardIconsSet.NAME_DELETE_KEY, R.drawable.sf_delete_left, onKeyColor)
        addIcon(KeyboardIconsSet.NAME_SETTINGS_KEY, R.drawable.sf_gearshape, onKeyColor)
        addIcon(KeyboardIconsSet.NAME_SPACE_KEY, null, onKeyColor)
        addIcon(KeyboardIconsSet.NAME_SPACE_KEY_FOR_NUMBER_LAYOUT, R.drawable.space, onKeyColor)
        addIcon(KeyboardIconsSet.NAME_ENTER_KEY, R.drawable.sf_return, enterKeyForeground)
        addIcon(KeyboardIconsSet.NAME_GO_KEY, R.drawable.sf_arrow_right, enterKeyForeground)
        addIcon(KeyboardIconsSet.NAME_SEARCH_KEY, R.drawable.sf_magnifyingglass, enterKeyForeground)
        addIcon(KeyboardIconsSet.NAME_SEND_KEY, R.drawable.sf_paperplane_fill, enterKeyForeground)
        addIcon(KeyboardIconsSet.NAME_NEXT_KEY, R.drawable.sf_chevron_right, enterKeyForeground)
        addIcon(KeyboardIconsSet.NAME_DONE_KEY, R.drawable.sf_checkmark, enterKeyForeground)
        addIcon(KeyboardIconsSet.NAME_PREVIOUS_KEY, R.drawable.sf_chevron_left, enterKeyForeground)
        addIcon(KeyboardIconsSet.NAME_TAB_KEY, R.drawable.sym_keyboard_tab_holo_dark, onKeyColor) // TODO: Correct tint
        addIcon(KeyboardIconsSet.NAME_ZWNJ_KEY, R.drawable.sym_keyboard_zwnj_lxx_dark, onKeyColor)
        addIcon(KeyboardIconsSet.NAME_ZWJ_KEY, R.drawable.sym_keyboard_zwj_lxx_dark, onPrimary)
        addIcon(KeyboardIconsSet.NAME_NUMPAD, R.drawable.ic_numpad_1234, onKeyColor)
        addIcon(KeyboardIconsSet.NAME_JAPANESE_KEY, R.drawable.japanesekey, onKeyColor)

        addIcon(KeyboardIconsSet.NAME_EMOJI_ACTION_KEY, R.drawable.sf_face_smiling, onPrimary)
        addIcon(KeyboardIconsSet.NAME_EMOJI_NORMAL_KEY, R.drawable.sf_face_smiling, onKeyColor)

        // Add by name (action_emoji)
        AllActionsMap.forEach { (i, it) ->
            addIcon("action_${i}", it.icon, onKeyColor)
        }

        // Add by id (action_0)
        AllActions.forEachIndexed { i, it ->
            addIcon("action_${i}", it.icon, onKeyColor)
        }

        if(!showKeyHints) {
            colors[R.styleable.Keyboard_Key_keyHintLetterColor] = transparent
            colors[R.styleable.Keyboard_Key_keyHintLabelColor] = transparent
        }

        if(expertMode) {
            colors[R.styleable.Keyboard_Key_keyTextColor] = transparent
            colors[R.styleable.Keyboard_Key_keyTextInactivatedColor] = transparent
            colors[R.styleable.Keyboard_Key_keyHintLetterColor] = transparent
            colors[R.styleable.Keyboard_Key_keyHintLabelColor] = transparent


            // Note: We don't fully hide some things, but fade them away as they may be important landmarks
            colors[R.styleable.Keyboard_Key_functionalTextColor] = onKeyColorThird
        }

        keyboardBackground = coloredRectangle(0x00000000)

        val roundness = advanced.keyRoundness
        val keyCornerRadius = if (isIOSGlass) 8.5.dp * roundness else 9.dp * roundness

        val spaceCornerRadius = if(keyBorders) {
            keyCornerRadius
        } else {
            48.dp * roundness
        }

        val actionKeyRadius = if (isIOSGlass) 8.5.dp * roundness else 128.dp * roundness
        val iosPalette = if (isIOSGlass) {
            LiquidGlassTokens.forDarkMode(
                colorScheme.isDark,
                LiquidGlassCustomization(
                    bgOpacity = context.getSettingBlocking(KeyboardBgOpacitySetting),
                    bgBlur = context.getSettingBlocking(KeyboardBgBlurSetting),
                    keyOpacity = context.getSettingBlocking(KeyBgOpacitySetting),
                    keyFrostRim = context.getSettingBlocking(KeyFrostRimSetting)
                )
            )
        } else null

        keyStyles = if (iosPalette != null) {
            val shadow = iosPalette.keyShadow.toArgb()
            val specular = iosPalette.keyTopSpecular.toArgb()
            val textFg = iosPalette.textPrimary.toArgb()
            val shiftActiveFg = Color.Black.toArgb()
            val shiftActiveBg = Color.White.toArgb()
            mapOf(
                KeyVisualStyle.Action to makeIOSGlassVisualStyle(
                    iosPalette.keyCapAction.toArgb(),
                    iosPalette.keyCapActionPressed.toArgb(),
                    Color.White.toArgb(),
                    Color.White.toArgb(),
                    shadow,
                    specular,
                    actionKeyRadius
                ),
                KeyVisualStyle.Normal to if (keyBorders) {
                    makeIOSGlassVisualStyle(
                        iosPalette.keyCap.toArgb(),
                        iosPalette.keyCapPressed.toArgb(),
                        if (expertMode) transparent else textFg,
                        if (expertMode) transparent else textFg,
                        shadow,
                        specular,
                        keyCornerRadius
                    )
                } else {
                    makeVisualStyle(transparent, if (expertMode) transparent else textFg, highlight, highlightForeground, keyCornerRadius)
                },
                KeyVisualStyle.MoreKey to VisualStyleDescriptor(
                    backgroundDrawable = null,
                    foregroundColor = textFg,
                    backgroundDrawablePressed = coloredRoundedRectangle(iosPalette.accent.toArgb(), dp(keyCornerRadius)),
                    foregroundColorPressed = Color.White.toArgb()
                ),
                KeyVisualStyle.Functional to if (keyBorders) {
                    makeIOSGlassVisualStyle(
                        iosPalette.keyCapSpecial.toArgb(),
                        iosPalette.keyCapSpecialPressed.toArgb(),
                        textFg,
                        textFg,
                        shadow,
                        specular,
                        keyCornerRadius
                    )
                } else {
                    makeVisualStyle(transparent, textFg, highlight, highlightForeground, keyCornerRadius)
                },
                KeyVisualStyle.StickyOff to if (keyBorders) {
                    makeIOSGlassVisualStyle(
                        iosPalette.keyCapSpecial.toArgb(),
                        iosPalette.keyCapSpecialPressed.toArgb(),
                        textFg,
                        textFg,
                        shadow,
                        specular,
                        keyCornerRadius
                    )
                } else {
                    makeVisualStyle(transparent, textFg, highlight, highlightForeground, keyCornerRadius)
                },
                KeyVisualStyle.NoBackground to makeVisualStyle(transparent, onBackground, highlight, highlightForeground, keyCornerRadius),
                KeyVisualStyle.StickyOn to makeIOSGlassVisualStyle(
                    shiftActiveBg,
                    iosPalette.keyCapPressed.toArgb(),
                    shiftActiveFg,
                    shiftActiveFg,
                    shadow,
                    specular,
                    keyCornerRadius
                ),
                KeyVisualStyle.Spacebar to if (keyBorders) {
                    makeIOSGlassVisualStyle(
                        iosPalette.keyCap.toArgb(),
                        iosPalette.keyCapPressed.toArgb(),
                        textFg,
                        textFg,
                        shadow,
                        specular,
                        spaceCornerRadius
                    )
                } else {
                    makeVisualStyle(highlight, textFg, background, onBackground, spaceCornerRadius)
                }
            )
        } else mapOf(
            KeyVisualStyle.Action to if(expertMode) {
                VisualStyleDescriptor(
                    backgroundDrawable = coloredRoundedRectangle(colorScheme.outline.copy(alpha = 0.1f).toArgb(), dp(actionKeyRadius)),
                    foregroundColor    = colorScheme.onSurface.copy(alpha = 0.6f).toArgb(),

                    backgroundDrawablePressed = coloredRoundedRectangle(colorScheme.outline.copy(alpha = 0.6f).toArgb(), dp(actionKeyRadius)),
                    foregroundColorPressed    = colorScheme.onSurface.toArgb()
                )
            } else {
                VisualStyleDescriptor(
                    backgroundDrawable = coloredRoundedRectangle(colorScheme.primary.toArgb(), dp(actionKeyRadius)),
                    foregroundColor    = colorScheme.onPrimary.toArgb(),

                    backgroundDrawablePressed = coloredRoundedRectangle(colorScheme.secondaryContainer.toArgb(), dp(actionKeyRadius)),
                    foregroundColorPressed    = colorScheme.onSecondaryContainer.toArgb()
                )
            },

            KeyVisualStyle.Normal to if(keyBorders) {
                makeVisualStyle(
                    keyColor,
                    if(expertMode) transparent else onKeyColor,
                    highlight, highlightForeground,
                    keyCornerRadius,
                )
            } else {
                makeVisualStyle(
                    transparent,
                    if(expertMode) transparent else onKeyColor,
                    highlight, highlightForeground,
                    keyCornerRadius
                )
            },

            KeyVisualStyle.MoreKey to VisualStyleDescriptor(
                // was previously coloredRoundedRectangle(colorScheme.keyboardPress.toArgb(), dp(keyCornerRadius)),
                // but it doesn't seem necessary anymore, because MoreKeysKeyboardView draws the same background
                backgroundDrawable = null,
                foregroundColor = colorScheme.onKeyboardContainer.toArgb(),

                backgroundDrawablePressed = coloredRoundedRectangle(primary, dp(keyCornerRadius)),
                foregroundColorPressed = onPrimary
            ),

            KeyVisualStyle.Functional to if(keyBorders) {
                makeVisualStyle(
                    functionalKeyColor,
                    if(expertMode) Color(onKeyColor).copy(alpha = 0.2f).toArgb() else onKeyColor,
                    highlight, highlightForeground,
                    keyCornerRadius
                )
            } else {
                makeVisualStyle(
                    transparent,
                    if(expertMode) Color(onKeyColor).copy(alpha = 0.2f).toArgb() else onKeyColor,
                    highlight, highlightForeground,
                    keyCornerRadius
                )
            },

            KeyVisualStyle.StickyOff to if(keyBorders) {
                makeVisualStyle(
                    keyColor,
                    if(expertMode) Color(onKeyColor).copy(alpha = 0.2f).toArgb() else onKeyColor,
                    highlight, highlightForeground,
                    keyCornerRadius
                )
            } else {
                makeVisualStyle(
                    transparent,
                    if(expertMode) Color(onKeyColor).copy(alpha = 0.2f).toArgb() else onKeyColor,
                    highlight, highlightForeground,
                    keyCornerRadius
                )
            },

            KeyVisualStyle.NoBackground to makeVisualStyle(transparent, onBackground, highlight, highlightForeground, keyCornerRadius),

            KeyVisualStyle.StickyOn to makeVisualStyle(
                colorScheme.secondary.toArgb(),
                colorScheme.onSecondary.toArgb(),
                highlight, highlightForeground,
                keyCornerRadius
            ),

            KeyVisualStyle.Spacebar to when {
                keyBorders -> makeVisualStyle(keyColor, onKeyColor, highlight, highlightForeground, spaceCornerRadius)
                expertMode -> makeVisualStyle(
                    colorScheme.outline.copy(alpha = 0.1f).toArgb(),
                    onKeyColor,
                    highlight, highlightForeground,
                    spaceCornerRadius
                )
                else -> makeVisualStyle(
                    highlight,
                    onKeyColor,
                    background, onBackground,
                    spaceCornerRadius
                )
            }
        )

        keyBackground = keyStyles[KeyVisualStyle.Normal]!!.backgroundDrawable!!

        keyFeedback = if (iosPalette != null) {
            KeyBackground(
                foregroundColor = iosPalette.textPrimary.toArgb(),
                outlineColor = null,
                background = IOSKeyMagnifierDrawable(
                    fillColor = if (colorScheme.isDark) Color(0xF53B3C42).toArgb() else Color(0xFCFFFFFF).toArgb(),
                    shadowColor = iosPalette.keyShadow.toArgb(),
                    rimColor = if (colorScheme.isDark) Color.White.copy(alpha = 0.24f).toArgb() else Color.Black.copy(alpha = 0.14f).toArgb(),
                    cornerRadiusPx = dp(11.dp),
                    stemCornerRadiusPx = dp(keyCornerRadius),
                    density = context.resources.displayMetrics.density
                )
            )
        } else {
            KeyBackground(
                foregroundColor = colorScheme.onKeyboardContainer.toArgb(),
                outlineColor = null,
                background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(colorScheme.keyboardPress.toArgb(), colorScheme.keyboardPress.toArgb()),
                ).apply {
                    cornerRadius = dp(keyCornerRadius)
                }
            )
        }

        colors[R.styleable.Keyboard_Key_keyPreviewTextColor] = colorScheme.onKeyboardContainer.toArgb()

        moreKeysTextColor = colorScheme.onKeyboardContainer.toArgb()
        moreKeysKeyboardBackground = kdcMatcher.matchMoreKeysKeyboardBackground("") ?: if (iosPalette != null) {
            IOSMoreKeysPanelDrawable(
                fillColor = if (colorScheme.isDark) Color(0xF536363A).toArgb() else Color(0xFCFFFFFF).toArgb(),
                shadowColor = iosPalette.keyShadow.toArgb(),
                borderColor = if (colorScheme.isDark) Color.White.copy(alpha = 0.22f).toArgb() else Color.Black.copy(alpha = 0.12f).toArgb(),
                cornerRadiusPx = dp(12.dp),
                shadowOffsetPx = dp(2.dp),
                borderWidthPx = dp(0.75.dp)
            )
        } else {
            coloredRoundedRectangle(colorScheme.keyboardPress.toArgb(), dp(keyCornerRadius))
        }

        assert(icons.keys == KeyboardIconsSet.validIcons) {
            "Icons differ. Missing: ${KeyboardIconsSet.validIcons - icons.keys}, extraneous: ${icons.keys - KeyboardIconsSet.validIcons}"
        }
    }
}