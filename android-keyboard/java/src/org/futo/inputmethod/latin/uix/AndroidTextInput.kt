package org.futo.inputmethod.latin.uix

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Build
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.settings.ContinuousSquircle
import org.futo.inputmethod.latin.uix.settings.iosPalette

@Composable
fun AndroidTextInput(allowPredictions: Boolean = true, customOptions: Set<String> = setOf(), autoshow: Boolean = true) {
    val context = LocalContext.current
    val palette = iosPalette()
    val fgColor = palette.onSurface
    val hintColor = palette.onSurfaceMuted
    val primaryColor = MaterialTheme.colorScheme.primary

    if(!LocalInspectionMode.current) {
        val editText = remember {
            EditText(context).apply {
                inputType = EditorInfo.TYPE_CLASS_TEXT

                privateImeOptions = (customOptions + if(!allowPredictions) {
                    listOf("org.futo.inputmethod.latin.NoSuggestions")
                } else {
                    listOf()
                }).joinToString { "$it=1" }

                isSingleLine = !allowPredictions

                setHint(R.string.settings_try_typing_here)
                setBackgroundColor(AndroidColor.TRANSPARENT)
                background = null
                setPadding(0, 0, 0, 0)
                setTextColor(fgColor.toArgb())
                setHintTextColor(hintColor.toArgb())
            }
        }

        LaunchedEffect(fgColor, hintColor, primaryColor) {
            editText.setBackgroundColor(AndroidColor.TRANSPARENT)
            editText.background = null
            editText.setTextColor(fgColor.toArgb())
            editText.setHintTextColor(hintColor.toArgb())
            editText.highlightColor = primaryColor.copy(alpha = 0.7f).toArgb()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                editText.textCursorDrawable?.setTint(primaryColor.toArgb())
                editText.textSelectHandle?.setTint(primaryColor.toArgb())
                editText.textSelectHandleLeft?.setTint(primaryColor.toArgb())
                editText.textSelectHandleRight?.setTint(primaryColor.toArgb())
            }
        }

        val shape = ContinuousSquircle(18.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(shape)
                .background(palette.surfaceContainer, shape)
                .border(0.5.dp, palette.outline, shape)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            AndroidView({ editText }, modifier = Modifier.fillMaxWidth())
        }

        LaunchedEffect(Unit) {
            delay(50L)
            editText.requestFocus()
            if(autoshow) {
                val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE)
                        as InputMethodManager
                imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
            }
        }
    }
}