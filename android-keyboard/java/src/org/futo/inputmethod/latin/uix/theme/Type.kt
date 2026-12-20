package org.futo.inputmethod.latin.uix.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object SfProFonts {
    @Volatile
    private var initialized = false

    @Volatile
    var textFamily: FontFamily = FontFamily.SansSerif
        private set

    @Volatile
    var displayFamily: FontFamily = FontFamily.SansSerif
        private set

    @Volatile
    var displayRegularTypeface: Typeface? = null
        private set

    @Volatile
    var displayMediumTypeface: Typeface? = null
        private set

    @Volatile
    var displaySemiboldTypeface: Typeface? = null
        private set

    @Volatile
    var displayBoldTypeface: Typeface? = null
        private set

    @Volatile
    var textRegularTypeface: Typeface? = null
        private set

    @Volatile
    var textMediumTypeface: Typeface? = null
        private set

    @Volatile
    var textSemiboldTypeface: Typeface? = null
        private set

    @Volatile
    var textBoldTypeface: Typeface? = null
        private set

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val assets = context.assets
            try {
                textRegularTypeface = Typeface.createFromAsset(assets, "fonts/Inter-Regular.ttf")
                textMediumTypeface = Typeface.createFromAsset(assets, "fonts/Inter-Medium.ttf")
                textSemiboldTypeface = Typeface.createFromAsset(assets, "fonts/Inter-SemiBold.ttf")
                textBoldTypeface = Typeface.createFromAsset(assets, "fonts/Inter-Bold.ttf")

                displayRegularTypeface = textRegularTypeface
                displayMediumTypeface = textMediumTypeface
                displaySemiboldTypeface = textSemiboldTypeface
                displayBoldTypeface = textBoldTypeface

                val interFamily = FontFamily(
                    Font(path = "fonts/Inter-Regular.ttf", assetManager = assets, weight = FontWeight.Normal),
                    Font(path = "fonts/Inter-Medium.ttf", assetManager = assets, weight = FontWeight.Medium),
                    Font(path = "fonts/Inter-SemiBold.ttf", assetManager = assets, weight = FontWeight.SemiBold),
                    Font(path = "fonts/Inter-Bold.ttf", assetManager = assets, weight = FontWeight.Bold),
                )

                textFamily = interFamily
                displayFamily = interFamily
            } catch (_: Throwable) {
                // Keep SansSerif fallback in headless unit tests / previews without assets
            } finally {
                initialized = true
            }
        }
    }
}

data object Typography {
    data object Heading {
        val MediumMl: TextStyle
            get() = TextStyle(
                fontFamily = SfProFonts.displayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.2).sp
            )

        val Medium: TextStyle
            get() = TextStyle(
                fontFamily = SfProFonts.displayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.2).sp
            )

        val RegularMl: TextStyle
            get() = TextStyle(
                fontFamily = SfProFonts.displayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 20.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.15).sp
            )

        val Regular: TextStyle
            get() = TextStyle(
                fontFamily = SfProFonts.displayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 20.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.15).sp
            )
    }

    data object Body {
        val MediumMl: TextStyle
            get() = TextStyle(
                fontFamily = SfProFonts.textFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )

        val Medium: TextStyle
            get() = TextStyle(
                fontFamily = SfProFonts.textFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 16.sp
            )

        val RegularMl: TextStyle
            get() = TextStyle(
                fontFamily = SfProFonts.textFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )

        val Regular: TextStyle
            get() = TextStyle(
                fontFamily = SfProFonts.textFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 16.sp
            )
    }

    val SmallMl: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 18.sp
        )

    val Small: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 14.sp
        )

    val KeyLabel: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.textFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 18.sp
        )

    val NumericDisplay: TextStyle
        get() = TextStyle(
            fontFamily = SfProFonts.displayFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
            lineHeight = 26.sp,
            fontFeatureSettings = "tnum"
        )
}
