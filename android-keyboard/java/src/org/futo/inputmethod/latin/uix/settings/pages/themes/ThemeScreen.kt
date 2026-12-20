package org.futo.inputmethod.latin.uix.settings.pages.themes

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalTextInputService
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeOptions
import androidx.compose.ui.text.input.PlatformImeOptions
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TextInputSession
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.THEME_KEY
import org.futo.inputmethod.latin.uix.findActivity
import org.futo.inputmethod.latin.uix.settings.IMPORT_RESOURCE_FILE_REQUEST
import org.futo.inputmethod.latin.uix.settings.IOSAlertDialog
import org.futo.inputmethod.latin.uix.settings.IOSFloatingBackButton
import org.futo.inputmethod.latin.uix.settings.IOSGlassPillButton
import org.futo.inputmethod.latin.uix.settings.IOSType
import org.futo.inputmethod.latin.uix.settings.LocalIOSSettingsPalette
import org.futo.inputmethod.latin.uix.settings.ProgressiveBlurEdge
import org.futo.inputmethod.latin.uix.settings.RotatingChevronIcon
import org.futo.inputmethod.latin.uix.settings.Route
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.theme.LocalLiquidGlassBackdrop
import org.futo.inputmethod.latin.uix.theme.ZipThemes
import org.futo.inputmethod.latin.uix.theme.selector.ThemePicker
import org.futo.inputmethod.latin.uix.theme.selector.ZipThemePreview

@Composable
fun DeleteCustomThemeDialog(name: String, navController: NavHostController) {
    val context = LocalContext.current
    IOSAlertDialog(
        onDismissRequest = { navController.navigateUp() },
        title = stringResource(R.string.theme_settings_custom_theme_delete_title),
        iconRes = R.drawable.trash,
        iconTint = iosPalette().accentRed,
        body = {
            ZipThemePreview(ZipThemes.custom(name), true, Modifier, null) { }
        },
        confirmText = stringResource(R.string.theme_settings_custom_theme_delete_confirm),
        onConfirm = {
            ZipThemes.delete(context, ZipThemes.custom(name))
            navController.navigateUp()
        },
        confirmDestructive = true,
        dismissText = stringResource(R.string.theme_settings_custom_theme_delete_cancel),
        onDismiss = { navController.navigateUp() }
    )
}

@Composable
fun CustomThemeDialog(navController: NavHostController = rememberNavController()) {
    val pickLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            uri ?: return@rememberLauncherForActivityResult
            navController.navigateUp()
            navController.navigate(Route.CustomTheme(uri.toString()))
        }
    )

    val context = LocalContext.current
    IOSAlertDialog(
        onDismissRequest = { navController.navigateUp() },
        title = stringResource(R.string.theme_settings_add_new_theme),
        bodyText = stringResource(R.string.theme_settings_add_new_theme_question),
        iconRes = R.drawable.themes,
        iconTint = iosPalette().accentPurple,
        confirmText = stringResource(R.string.theme_customizer_select_background_image_button),
        onConfirm = { pickLauncher.launch("image/*") },
        dismissText = stringResource(R.string.theme_customizer_load_custom_theme_file),
        onDismiss = {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/zip"
            }
            findActivity(context)!!.startActivityForResult(intent, IMPORT_RESOURCE_FILE_REQUEST)
            navController.navigateUp()
        }
    )
}

@Preview
@Composable
fun ThemeScreen(navController: NavHostController = rememberNavController()) {
    val (theme, _) = useDataStore(THEME_KEY.key, THEME_KEY.default)
    val palette = iosPalette()
    val backdrop = rememberLayerBackdrop()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val topBarHeight = statusTop + 56.dp

    val context = LocalContext.current
    val enableKeyboardPreview = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
    var showKeyboard by remember { mutableStateOf(false) }

    if (enableKeyboardPreview) {
        val textInputService = LocalTextInputService.current
        val rootView = (context as? Activity)?.window?.decorView?.rootView
        val session = remember { mutableStateOf<TextInputSession?>(null) }

        DisposableEffect(showKeyboard, theme) {
            val service = textInputService ?: return@DisposableEffect onDispose { }

            if (showKeyboard) {
                session.value = service.startInput(
                    TextFieldValue(""),
                    imeOptions = ImeOptions.Default.copy(
                        platformImeOptions = PlatformImeOptions(
                            privateImeOptions = "org.futo.inputmethod.latin.NoSuggestions=1"
                        )
                    ),
                    onEditCommand = { },
                    onImeActionPerformed = { }
                )
            }

            onDispose {
                service.stopInput(session.value ?: return@onDispose)
            }
        }

        rootView?.let { view ->
            DisposableEffect(view) {
                ViewCompat.setOnApplyWindowInsetsListener(view) { _, insets ->
                    val isKeyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
                    if (!isKeyboardVisible && showKeyboard) {
                        showKeyboard = false
                    }
                    insets
                }

                onDispose {
                    ViewCompat.setOnApplyWindowInsetsListener(view, null)
                }
            }
        }
    }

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
                ThemePicker(
                    onDeleteCustomTheme = { navController.navigate(Route.DeleteTheme(it)) },
                    onCustomTheme = { navController.navigate("customThemeDialog") },
                    contentPadding = PaddingValues(
                        top = topBarHeight + 4.dp,
                        bottom = navBottom + if (enableKeyboardPreview) 84.dp else 28.dp
                    ),
                    header = {
                        Text(
                            text = stringResource(R.string.theme_settings_title),
                            style = IOSType.LargeTitle,
                            color = palette.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp)
                        )
                    }
                )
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

            if (enableKeyboardPreview) {
                ProgressiveBlurEdge(
                    backdrop = backdrop,
                    surfaceColor = palette.surface,
                    isTop = false,
                    height = navBottom + 88.dp,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 18.dp, bottom = navBottom + 16.dp)
                ) {
                    IOSGlassPillButton(onClick = { showKeyboard = !showKeyboard }) {
                        RotatingChevronIcon(!showKeyboard, tint = palette.accentBlue)
                        Text(
                            text = stringResource(R.string.settings_try_typing_here),
                            style = IOSType.Caption,
                            color = palette.onSurface
                        )
                    }
                }
            }
        }
    }
}
