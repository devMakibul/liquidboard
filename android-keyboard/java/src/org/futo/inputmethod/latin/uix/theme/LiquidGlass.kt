package org.futo.inputmethod.latin.uix.theme

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.annotation.ColorInt
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.futo.inputmethod.latin.uix.LocalKeyboardScheme
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.shapes.RoundedCornerStyle
import com.kyant.shapes.RoundedRectangle
import com.kyant.shapes.UnevenRoundedRectangle

val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }
val LocalIsLiquidGlassTheme = staticCompositionLocalOf { false }

data class LiquidGlassCustomization(
    val bgOpacity: Float = 0.78f,
    val bgBlur: Float = 0.55f,
    val keyOpacity: Float = 0.50f,
    val keyFrostRim: Float = 0.0f
)

val LocalLiquidGlassCustomization = compositionLocalOf { LiquidGlassCustomization() }

@Composable
@ReadOnlyComposable
fun currentLiquidGlassPalette(
    isDark: Boolean = LocalKeyboardScheme.current.isDark
): LiquidGlassPalette = LiquidGlassTokens.forDarkMode(isDark, LocalLiquidGlassCustomization.current)

data class LiquidGlassPalette(
    val sheetSurface: Color,
    val sheetSurfaceSecondary: Color,
    val sheetTopRim: Color,
    val keyCap: Color,
    val keyCapPressed: Color,
    val keyCapSpecial: Color,
    val keyCapSpecialPressed: Color,
    val keyCapAction: Color,
    val keyCapActionPressed: Color,
    val keyShadow: Color,
    val keyTopSpecular: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val divider: Color,
    val glassPillTint: Color,
    val glassPillTintStrong: Color,
    val glassTileTint: Color,
    val glassTilePressedTint: Color,
    val settingsBackground: Color,
    val settingsCardSurface: Color
)

object LiquidGlassTokens {
    val Light = LiquidGlassPalette(
        sheetSurface = Color(0xBAE4E8F0),
        sheetSurfaceSecondary = Color(0xCCD8DDE8),
        sheetTopRim = Color.Black.copy(alpha = 0.09f),
        keyCap = Color(0xD8FFFFFF),
        keyCapPressed = Color(0xF0E2E6EE),
        keyCapSpecial = Color(0x6E8E95A4),
        keyCapSpecialPressed = Color(0x9E7D8594),
        keyCapAction = Color(0xFF007AFF),
        keyCapActionPressed = Color(0xFF0062CC),
        keyShadow = Color.Transparent,
        keyTopSpecular = Color.Transparent,
        textPrimary = Color(0xFF000000),
        textSecondary = Color(0xFF5C5C62),
        accent = Color(0xFF007AFF),
        divider = Color(0x28000000),
        glassPillTint = Color.White.copy(alpha = 0.72f),
        glassPillTintStrong = Color.White.copy(alpha = 0.88f),
        glassTileTint = Color.White.copy(alpha = 0.74f),
        glassTilePressedTint = Color(0xFFE5E5EA).copy(alpha = 0.88f),
        settingsBackground = Color(0xFFF2F2F7),
        settingsCardSurface = Color(0xE8FFFFFF)
    )

    val Dark = LiquidGlassPalette(
        sheetSurface = Color(0xCC18191D),
        sheetSurfaceSecondary = Color(0xD8141519),
        sheetTopRim = Color.White.copy(alpha = 0.14f),
        keyCap = Color(0x38FFFFFF),
        keyCapPressed = Color(0x54FFFFFF),
        keyCapSpecial = Color(0x1EFFFFFF),
        keyCapSpecialPressed = Color(0x34FFFFFF),
        keyCapAction = Color(0xFF0A84FF),
        keyCapActionPressed = Color(0xFF0068D6),
        keyShadow = Color.Transparent,
        keyTopSpecular = Color.Transparent,
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFA6A6AE),
        accent = Color(0xFF0A84FF),
        divider = Color(0x30FFFFFF),
        glassPillTint = Color(0x30FFFFFF),
        glassPillTintStrong = Color(0x46FFFFFF),
        glassTileTint = Color(0x38FFFFFF),
        glassTilePressedTint = Color(0x52FFFFFF),
        settingsBackground = Color(0xFF000000),
        settingsCardSurface = Color(0xE01C1C1E)
    )

    private fun scaleGlassAlpha(defaultAlpha: Float, slider: Float, pivot: Float, maxAlpha: Float): Float {
        val s = slider.coerceIn(0f, 1f)
        return if (s <= pivot) {
            (s / pivot.coerceAtLeast(0.01f)) * defaultAlpha
        } else {
            defaultAlpha + ((s - pivot) / (1f - pivot).coerceAtLeast(0.01f)) * (maxAlpha - defaultAlpha)
        }.coerceIn(0f, 1f)
    }

    fun forDarkMode(isDark: Boolean, custom: LiquidGlassCustomization = LiquidGlassCustomization()): LiquidGlassPalette {
        val base = if (isDark) Dark else Light
        if (custom == LiquidGlassCustomization()) return base

        val rimAlpha = custom.keyFrostRim.coerceIn(0f, 1f) * (if (isDark) 0.55f else 0.85f)
        val shadowAlpha = custom.keyFrostRim.coerceIn(0f, 1f) * (if (isDark) 0.30f else 0.16f)
        val keyOp = custom.keyOpacity
        val bgOp = custom.bgOpacity

        return base.copy(
            sheetSurface = base.sheetSurface.copy(alpha = scaleGlassAlpha(base.sheetSurface.alpha, bgOp, 0.78f, 1.0f)),
            sheetSurfaceSecondary = base.sheetSurfaceSecondary.copy(alpha = scaleGlassAlpha(base.sheetSurfaceSecondary.alpha, bgOp, 0.78f, 1.0f)),
            sheetTopRim = base.sheetTopRim.copy(alpha = (base.sheetTopRim.alpha * (bgOp / 0.78f).coerceAtLeast(0.15f)).coerceIn(0f, 0.6f)),
            keyCap = base.keyCap.copy(alpha = scaleGlassAlpha(base.keyCap.alpha, keyOp, 0.50f, 0.94f)),
            keyCapPressed = base.keyCapPressed.copy(alpha = scaleGlassAlpha(base.keyCapPressed.alpha, keyOp, 0.50f, 0.98f)),
            keyCapSpecial = base.keyCapSpecial.copy(alpha = scaleGlassAlpha(base.keyCapSpecial.alpha, keyOp, 0.50f, 0.86f)),
            keyCapSpecialPressed = base.keyCapSpecialPressed.copy(alpha = scaleGlassAlpha(base.keyCapSpecialPressed.alpha, keyOp, 0.50f, 0.94f)),
            glassPillTint = base.glassPillTint.copy(alpha = scaleGlassAlpha(base.glassPillTint.alpha, keyOp, 0.50f, 0.94f)),
            glassPillTintStrong = base.glassPillTintStrong.copy(alpha = scaleGlassAlpha(base.glassPillTintStrong.alpha, keyOp, 0.50f, 0.98f)),
            glassTileTint = base.glassTileTint.copy(alpha = scaleGlassAlpha(base.glassTileTint.alpha, keyOp, 0.50f, 0.94f)),
            glassTilePressedTint = base.glassTilePressedTint.copy(alpha = scaleGlassAlpha(base.glassTilePressedTint.alpha, keyOp, 0.50f, 0.98f)),
            keyShadow = if (shadowAlpha > 0.005f) Color.Black.copy(alpha = shadowAlpha) else Color.Transparent,
            keyTopSpecular = if (rimAlpha > 0.005f) Color.White.copy(alpha = rimAlpha) else Color.Transparent
        )
    }
}

/**
 * Window background drawable clipped strictly to the active keyboard bounds so SurfaceFlinger's
 * cross-window background blur blurs behind the keyboard sheet without blurring the app above.
 */
class ImeBlurBackgroundDrawable : Drawable() {
    private var clipLeft = 0
    private var clipTop = 0
    private var clipRight = 0
    private var clipBottom = 0
    private var cornerRadiusPx = 0f

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x06FFFFFF
    }
    private val rectF = RectF()

    fun updateRegion(
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        cornerRadiusPx: Float,
        isDark: Boolean
    ): Boolean {
        val nextColor = if (isDark) 0x06000000 else 0x06FFFFFF
        if (clipLeft == left && clipTop == top && clipRight == right &&
            clipBottom == bottom && this.cornerRadiusPx == cornerRadiusPx &&
            fillPaint.color == nextColor
        ) {
            return false
        }
        clipLeft = left
        clipTop = top
        clipRight = right
        clipBottom = bottom
        this.cornerRadiusPx = cornerRadiusPx
        fillPaint.color = nextColor
        invalidateSelf()
        return true
    }

    override fun draw(canvas: Canvas) {
        if (clipRight <= clipLeft || clipBottom <= clipTop) return
        rectF.set(
            clipLeft.toFloat(),
            clipTop.toFloat(),
            clipRight.toFloat(),
            clipBottom.toFloat() + cornerRadiusPx
        )
        canvas.drawRoundRect(rectF, cornerRadiusPx, cornerRadiusPx, fillPaint)
    }

    override fun getOutline(outline: Outline) {
        if (clipRight <= clipLeft || clipBottom <= clipTop) {
            outline.setEmpty()
            return
        }
        outline.setRoundRect(
            clipLeft,
            clipTop,
            clipRight,
            clipBottom + cornerRadiusPx.toInt(),
            cornerRadiusPx
        )
        outline.alpha = 1.0f
    }

    override fun setAlpha(alpha: Int) {
        fillPaint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        fillPaint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

private const val LIQUID_GLASS_SHEET_AGSL = """
uniform float2 iResolution;
uniform float iCornerRadius;
uniform float iIsDark;
uniform float iBgOpacity;

float sdRoundedTopBox(float2 p, float2 halfSize, float topRadius) {
    float r = (p.y < 0.0) ? topRadius : 0.0;
    float2 q = abs(p) - halfSize + float2(r);
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

half4 main(float2 fragCoord) {
    float2 halfSize = iResolution * 0.5;
    float2 centered = fragCoord - halfSize;
    float d = sdRoundedTopBox(centered, halfSize, iCornerRadius);

    float eps = 2.0;
    float dX = sdRoundedTopBox(centered + float2(eps, 0.0), halfSize, iCornerRadius);
    float dY = sdRoundedTopBox(centered + float2(0.0, eps), halfSize, iCornerRadius);
    float2 normal = normalize(float2(dX - d, dY - d) + float2(0.0001));

    float depthInside = max(-d, 0.0);
    float2 uv = fragCoord / max(iResolution, float2(1.0));
    float topGrad = smoothstep(0.0, 1.0, uv.y);

    // Pure neutral frosted glass sheet (no artificial rainbow hues when idle)
    float3 lightRgb = mix(float3(0.91, 0.925, 0.955), float3(0.84, 0.865, 0.91), topGrad);
    float3 darkRgb  = mix(float3(0.115, 0.120, 0.135), float3(0.082, 0.086, 0.098), topGrad);
    float3 glassRgb = mix(lightRgb, darkRgb, iIsDark);

    // Delicate neutral Fresnel edge sheen along top curved boundary
    float topHighlight = clamp(-normal.y, 0.0, 1.0) * exp(-depthInside / 6.0);
    glassRgb += float3(topHighlight * mix(0.10, 0.11, iIsDark));

    float baseAlpha = mix(mix(0.70, 0.78, topGrad), mix(0.74, 0.83, topGrad), iIsDark);
    float alpha = (iBgOpacity <= 0.78)
        ? mix(0.0, baseAlpha, clamp(iBgOpacity / 0.78, 0.0, 1.0))
        : mix(baseAlpha, 1.0, clamp((iBgOpacity - 0.78) / 0.22, 0.0, 1.0));
    glassRgb = clamp(glassRgb, 0.0, 1.0);
    return half4(glassRgb * alpha, alpha);
}
"""

fun keyboardTopSquircleShape(isFloating: Boolean): Shape = if (isFloating) {
    RoundedRectangle(24.dp, RoundedCornerStyle.Continuous)
} else {
    UnevenRoundedRectangle(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomEnd = 0.dp,
        bottomStart = 0.dp,
        style = RoundedCornerStyle.Continuous
    )
}

/**
 * Applies kyant0/backdrop Liquid Glass rendering (vibrancy -> blur -> refraction lens -> highlight -> tint),
 * automatically falling back to clean frosted translucency + top specular rim when [backdrop] is null or on older APIs.
 */
fun Modifier.liquidGlassSurface(
    backdrop: LayerBackdrop?,
    shape: Shape,
    tint: Color,
    isDark: Boolean,
    blurRadius: Dp = 14.dp,
    refractionHeight: Dp = 8.dp,
    refractionAmount: Dp = 16.dp,
    enableLens: Boolean = true,
    fallbackBorderAlpha: Float = if (isDark) 0.16f else 0.55f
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

    val topRim = Color.White.copy(alpha = fallbackBorderAlpha)
    val bottomRim = if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.08f)
    return this
        .clip(shape)
        .background(tint, shape)
        .border(
            width = 0.75.dp,
            brush = Brush.verticalGradient(listOf(topRim, bottomRim)),
            shape = shape
        )
}

/**
 * Ambient multi-stop backdrop ground for the Liquid Glass keyboard sheet so glass tiles, pills,
 * and overlays above it refract realistic light and specular gradients without creating RenderNode cycles.
 */
fun Modifier.liquidGlassSheetGround(
    palette: LiquidGlassPalette,
    isDark: Boolean,
    cornerRadius: Dp = 28.dp,
    bgOpacity: Float = 0.78f
): Modifier = composed {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(LIQUID_GLASS_SHEET_AGSL) }
        val darkFlag = if (isDark) 1f else 0f
        this.drawBehind {
            shader.setFloatUniform("iResolution", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
            shader.setFloatUniform("iCornerRadius", cornerRadius.toPx())
            shader.setFloatUniform("iIsDark", darkFlag)
            shader.setFloatUniform("iBgOpacity", bgOpacity.coerceIn(0f, 1f))
            drawRect(brush = ShaderBrush(shader))
        }
    } else {
        val top = palette.sheetSurface
        val mid = lerp(palette.sheetSurface, palette.sheetSurfaceSecondary, 0.55f)
        val bottom = palette.sheetSurfaceSecondary
        this.background(
            Brush.verticalGradient(
                colors = listOf(top, mid, bottom)
            )
        )
    }
}

/**
 * Builds an Apple-style continuous squircle Path (smooth G2 cubic Bezier corners instead of circular arcs).
 */
private fun buildSquirclePath(out: Path, left: Float, top: Float, right: Float, bottom: Float, radius: Float) {
    out.reset()
    val w = (right - left).coerceAtLeast(1f)
    val h = (bottom - top).coerceAtLeast(1f)
    val r = radius.coerceAtMost(minOf(w, h) * 0.5f)
    // Continuous corner factor extends curve lead-in ~1.5x for seamless G2 curvature
    val ext = (r * 1.48f).coerceAtMost(minOf(w, h) * 0.5f)
    val ctrl = r * 0.42f

    out.moveTo(left + ext, top)
    out.lineTo(right - ext, top)
    out.cubicTo(right - ctrl, top, right, top + ctrl, right, top + ext)
    out.lineTo(right, bottom - ext)
    out.cubicTo(right, bottom - ctrl, right - ctrl, bottom, right - ext, bottom)
    out.lineTo(left + ext, bottom)
    out.cubicTo(left + ctrl, bottom, left, bottom - ctrl, left, bottom - ext)
    out.lineTo(left, top + ext)
    out.cubicTo(left, top + ctrl, left + ctrl, top, left + ext, top)
    out.close()
}

/**
 * Canvas drawable that renders frosted iOS continuous-squircle key caps with no shadow or top border.
 */
class IOSGlassKeyDrawable(
    @ColorInt private val fillColor: Int,
    @ColorInt private val shadowColor: Int,
    @ColorInt private val topSpecularColor: Int,
    private val cornerRadiusPx: Float,
    private val shadowOffsetPx: Float,
    private val rimWidthPx: Float,
    private val pressed: Boolean = false
) : Drawable() {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = fillColor
    }

    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = shadowColor
    }

    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = rimWidthPx
    }

    private val squirclePath = Path()
    private val shadowRect = RectF()
    private val rimRect = RectF()
    private var lastHeight = -1f

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return

        val left = b.left.toFloat()
        val top = b.top.toFloat()
        val right = b.right.toFloat()
        val bottom = b.bottom.toFloat() - shadowOffsetPx

        if (!pressed && shadowOffsetPx > 0f && ((shadowColor ushr 24) > 0)) {
            shadowRect.set(left, top + shadowOffsetPx, right, bottom + shadowOffsetPx)
            canvas.drawRoundRect(shadowRect, cornerRadiusPx, cornerRadiusPx, shadowPaint)
        }

        buildSquirclePath(squirclePath, left, top, right, bottom, cornerRadiusPx)
        canvas.drawPath(squirclePath, fillPaint)

        if (rimWidthPx > 0f && ((topSpecularColor ushr 24) > 0)) {
            val h = (bottom - top).coerceAtLeast(1f)
            if (h != lastHeight) {
                lastHeight = h
                rimPaint.shader = LinearGradient(
                    0f, top, 0f, top + h * 0.48f,
                    topSpecularColor, 0x00FFFFFF,
                    Shader.TileMode.CLAMP
                )
            }
            val inset = rimWidthPx * 0.5f
            rimRect.set(left + inset, top + inset, right - inset, bottom - inset)
            canvas.drawRoundRect(rimRect, cornerRadiusPx, cornerRadiusPx, rimPaint)
        }
    }

    override fun setAlpha(alpha: Int) {
        fillPaint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        fillPaint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * Draws the iOS teardrop/flared key-magnifier callout bubble above a pressed key,
 * with a bottom stem matching the key cap width that flares cleanly outward into the upper glyph head.
 */
class IOSKeyMagnifierDrawable(
    @ColorInt private val fillColor: Int,
    @ColorInt private val shadowColor: Int,
    @ColorInt private val rimColor: Int,
    private val cornerRadiusPx: Float,
    private val stemCornerRadiusPx: Float,
    private val density: Float
) : Drawable() {

    private var stemOffsetPx: Float = 0f
    private var stemWidthPx: Float = 0f

    fun setStemGeometry(stemOffsetPx: Float, stemWidthPx: Float) {
        this.stemOffsetPx = stemOffsetPx
        this.stemWidthPx = stemWidthPx
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = fillColor
    }

    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = shadowColor
    }

    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = rimColor
    }

    private val path = android.graphics.Path()
    private val shadowPath = android.graphics.Path()

    private fun buildTeardropPath(out: android.graphics.Path, w: Float, h: Float, yShift: Float) {
        out.reset()
        val padX = 2f * density
        val top = 2f * density + yShift
        val bottom = h - 2f * density + yShift

        val headLeft = padX
        val headRight = w - padX
        val headW = (headRight - headLeft).coerceAtLeast(10f)
        val effectiveStemW = (if (stemWidthPx > 0f) stemWidthPx else headW * 0.68f).coerceAtMost(headW - 4f * density)
        val cx = (w * 0.5f + stemOffsetPx).coerceIn(headLeft + effectiveStemW * 0.5f, headRight - effectiveStemW * 0.5f)
        val stemLeft = cx - effectiveStemW * 0.5f
        val stemRight = cx + effectiveStemW * 0.5f

        val headCorner = cornerRadiusPx.coerceAtMost(headW * 0.35f)
        val stemCorner = stemCornerRadiusPx.coerceAtMost(effectiveStemW * 0.35f)

        val headBottomY = top + (bottom - top) * 0.44f
        val stemTopY = top + (bottom - top) * 0.62f

        out.moveTo(headLeft + headCorner, top)
        out.lineTo(headRight - headCorner, top)
        out.quadTo(headRight, top, headRight, top + headCorner)
        out.lineTo(headRight, headBottomY)
        out.cubicTo(
            headRight, headBottomY + (stemTopY - headBottomY) * 0.55f,
            stemRight, headBottomY + (stemTopY - headBottomY) * 0.45f,
            stemRight, stemTopY
        )
        out.lineTo(stemRight, bottom - stemCorner)
        out.quadTo(stemRight, bottom, stemRight - stemCorner, bottom)
        out.lineTo(stemLeft + stemCorner, bottom)
        out.quadTo(stemLeft, bottom, stemLeft, bottom - stemCorner)
        out.lineTo(stemLeft, stemTopY)
        out.cubicTo(
            stemLeft, headBottomY + (stemTopY - headBottomY) * 0.45f,
            headLeft, headBottomY + (stemTopY - headBottomY) * 0.55f,
            headLeft, headBottomY
        )
        out.lineTo(headLeft, top + headCorner)
        out.quadTo(headLeft, top, headLeft + headCorner, top)
        out.close()
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val w = b.width().toFloat()
        val h = b.height().toFloat()

        buildTeardropPath(shadowPath, w, h, 1.5f * density)
        canvas.drawPath(shadowPath, shadowPaint)

        buildTeardropPath(path, w, h, 0f)
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, rimPaint)
    }

    override fun setAlpha(alpha: Int) {
        fillPaint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        fillPaint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * Draws the iOS frosted glass callout pill for long-press accent/symbol selection.
 */
class IOSMoreKeysPanelDrawable(
    @ColorInt private val fillColor: Int,
    @ColorInt private val shadowColor: Int,
    @ColorInt private val borderColor: Int,
    private val cornerRadiusPx: Float,
    private val shadowOffsetPx: Float,
    private val borderWidthPx: Float
) : Drawable() {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = fillColor
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = shadowColor
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = borderWidthPx
        color = borderColor
    }

    private val rect = RectF()
    private val shadowRect = RectF()

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val left = b.left.toFloat()
        val top = b.top.toFloat()
        val right = b.right.toFloat()
        val bottom = b.bottom.toFloat() - shadowOffsetPx

        shadowRect.set(left, top + shadowOffsetPx, right, bottom + shadowOffsetPx)
        canvas.drawRoundRect(shadowRect, cornerRadiusPx, cornerRadiusPx, shadowPaint)

        rect.set(left, top, right, bottom)
        canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, fillPaint)

        val inset = borderWidthPx * 0.5f
        rect.inset(inset, inset)
        canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, borderPaint)
    }

    override fun setAlpha(alpha: Int) {
        fillPaint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        fillPaint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}


