package org.futo.inputmethod.latin

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.CompletionInfo
import android.view.inputmethod.CursorAnchorInfo
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InlineSuggestionsRequest
import android.view.inputmethod.InlineSuggestionsResponse
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodSubtype
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.futo.inputmethod.accessibility.AccessibilityUtils
import org.futo.inputmethod.engine.ExpandableSuggestionBarConfiguration
import org.futo.inputmethod.engine.GlobalIMEMessage
import org.futo.inputmethod.engine.IMEManager
import org.futo.inputmethod.engine.IMEMessage
import org.futo.inputmethod.engine.general.WordLearner
import org.futo.inputmethod.keyboard.MainKeyboardView
import org.futo.inputmethod.latin.SuggestedWords.SuggestedWordInfo
import org.futo.inputmethod.latin.common.Constants
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.uix.BasicThemeProvider
import org.futo.inputmethod.latin.uix.DataStoreHelper
import org.futo.inputmethod.latin.uix.DynamicThemeProvider
import org.futo.inputmethod.latin.uix.DynamicThemeProviderOwner
import org.futo.inputmethod.latin.uix.EmojiTracker.useEmoji
import org.futo.inputmethod.latin.uix.HiddenKeysSetting
import org.futo.inputmethod.latin.uix.KeyBgOpacitySetting
import org.futo.inputmethod.latin.uix.KeyBordersSetting
import org.futo.inputmethod.latin.uix.KeyFontSizeSetting
import org.futo.inputmethod.latin.uix.KeyFontWeightSetting
import org.futo.inputmethod.latin.uix.KeyFrostRimSetting
import org.futo.inputmethod.latin.uix.KeyHintsOpacitySetting
import org.futo.inputmethod.latin.uix.KeyHintsSetting
import org.futo.inputmethod.latin.uix.KeyboardBgBlurSetting
import org.futo.inputmethod.latin.uix.KeyboardBgOpacitySetting
import org.futo.inputmethod.latin.uix.KeyboardColorScheme
import org.futo.inputmethod.latin.uix.SUGGESTION_BLACKLIST
import org.futo.inputmethod.latin.uix.SettingsKey
import org.futo.inputmethod.latin.uix.THEME_KEY
import org.futo.inputmethod.latin.uix.TrackpadCursorController
import org.futo.inputmethod.latin.uix.UixManager
import org.futo.inputmethod.latin.uix.actions.CanThrowIfDebug
import org.futo.inputmethod.latin.uix.createInlineSuggestionsRequest
import org.futo.inputmethod.latin.uix.dataStore
import org.futo.inputmethod.latin.uix.differsFrom
import org.futo.inputmethod.latin.uix.forceUnlockDatastore
import org.futo.inputmethod.latin.uix.getSetting
import org.futo.inputmethod.latin.uix.getSettingBlocking
import org.futo.inputmethod.latin.uix.getSettingFlow
import org.futo.inputmethod.latin.uix.isDirectBootUnlocked
import org.futo.inputmethod.latin.uix.safeKeyboardPadding
import org.futo.inputmethod.latin.uix.setSetting
import org.futo.inputmethod.latin.uix.theme.SfProFonts
import org.futo.inputmethod.latin.uix.theme.ImeBlurBackgroundDrawable
import org.futo.inputmethod.latin.uix.theme.ThemeOption
import org.futo.inputmethod.latin.uix.theme.applyWindowColors
import org.futo.inputmethod.latin.uix.theme.getThemeOption
import org.futo.inputmethod.latin.uix.theme.orDefault
import org.futo.inputmethod.latin.uix.theme.presets.DefaultDarkScheme
import org.futo.inputmethod.latin.utils.JniUtils
import org.futo.inputmethod.updates.scheduleUpdateCheckingJob
import org.futo.inputmethod.v2keyboard.ComputedKeyboardSize
import org.futo.inputmethod.v2keyboard.FloatingKeyboardSize
import org.futo.inputmethod.v2keyboard.KeyboardSettings
import org.futo.inputmethod.v2keyboard.KeyboardSizeSettingKind
import org.futo.inputmethod.v2keyboard.KeyboardSizeStateProvider
import org.futo.inputmethod.v2keyboard.KeyboardSizingCalculator
import org.futo.inputmethod.v2keyboard.LayoutManager
import org.futo.inputmethod.v2keyboard.dimensionsSameAs
import org.futo.inputmethod.v2keyboard.getPrimaryLayoutOverride
import org.futo.inputmethod.v2keyboard.isFoldableInnerDisplayAllowed
import kotlin.math.roundToInt

/** Whether or not we can render into the navbar */
val SupportsNavbarExtension = Build.VERSION.SDK_INT >= 28

val SupportsNonComposing = Build.VERSION.SDK_INT >= 31

val UseTransparentNavbar =
    // https://github.com/futo-org/android-keyboard/issues/772
    !Build.MANUFACTURER.lowercase().contains("motorola")

val HideKeyboardWhenHardKeyboardConnected = SettingsKey(
    booleanPreferencesKey("hideKeyboardWhenHardKeyboardConnected"),
    false
)

private class UnlockedBroadcastReceiver(val onDeviceUnlocked: () -> Unit) : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_USER_UNLOCKED) {
            onDeviceUnlocked()
        }
    }
}

open class InputMethodServiceCompose : InputMethodService(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private lateinit var mLifecycleRegistry: LifecycleRegistry
    private lateinit var mViewModelStore: ViewModelStore
    private lateinit var mSavedStateRegistryController: SavedStateRegistryController

    fun setOwners() {
        val decorView = window.window?.decorView
        decorView?.setViewTreeLifecycleOwner(this)
        decorView?.setViewTreeViewModelStoreOwner(this)
        decorView?.setViewTreeSavedStateRegistryOwner(this)
    }

    override fun onCreate() {
        SfProFonts.init(applicationContext)
        super.onCreate()

        mLifecycleRegistry = LifecycleRegistry(this)
        mLifecycleRegistry.currentState = Lifecycle.State.INITIALIZED

        mViewModelStore = ViewModelStore()

        mSavedStateRegistryController = SavedStateRegistryController.create(this)
        mSavedStateRegistryController.performRestore(null)

        mLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        mLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
    }

    override fun onDestroy() {
        super.onDestroy()
        mLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        mLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    }

    override fun onWindowShown() {
        super.onWindowShown()
        mLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        mLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    }

    override val lifecycle: Lifecycle
        get() = mLifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry
        get() = mSavedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore
        get() = mViewModelStore

    internal var composeView: ComposeView? = null

    override fun onCreateInputView(): View =
        ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setParentCompositionContext(null)

            setOwners()

            composeView = this
        }
}

class LatinIME : InputMethodServiceCompose(), LatinIMELegacy.SuggestionStripController,
        DynamicThemeProviderOwner, FoldStateProvider, KeyboardSizeStateProvider {

    val imeManager = IMEManager(this)

    val latinIMELegacy = LatinIMELegacy(
        this as InputMethodService,
        this as LatinIMELegacy.SuggestionStripController,
    )

    val uixManager = UixManager(this)

    val trackpadController: TrackpadCursorController by lazy { TrackpadCursorController(this) }

    val sizingCalculator = KeyboardSizingCalculator(this, uixManager)

    private var activeThemeOption: ThemeOption? = null
    private val activeColorScheme = mutableStateOf(DefaultDarkScheme.obtainColors(this))
    private var pendingRecreateKeyboard: Boolean = false

    val colorScheme get() = activeColorScheme.value
    val keyboardColor get() = colorScheme.keyboardSurface.let { fallback ->
        drawableProvider?.keyboardColor?.let { androidx.compose.ui.graphics.Color(it) } ?: fallback
    }

    val size: MutableState<ComputedKeyboardSize?> = mutableStateOf(null)
    private fun calculateSize(): ComputedKeyboardSize? = sizingCalculator.calculate(
        getPrimaryLayoutOverride(currentInputEditorInfo) ?: latinIMELegacy.mKeyboardSwitcher.keyboard?.mId?.mKeyboardLayoutSetName ?: "qwerty",
        Settings.getInstance().current
    )

    private var drawableProvider: DynamicThemeProvider? = null

    private var settingsRefreshRequired = false
    private fun recreateKeyboard() {
        latinIMELegacy.updateTheme()

        val editorInfo = currentInputEditorInfo ?: getBaseInputEditorInfo() ?: EditorInfo()
        val switcher = latinIMELegacy.mKeyboardSwitcher
        if (settingsRefreshRequired || switcher.keyboard == null) {
            switcher.loadKeyboard(
                editorInfo,
                latinIMELegacy.mSettings.current,
                latinIMELegacy.currentAutoCapsState
            )
        } else {
            switcher.mState.onLoadKeyboard(
                editorInfo,
                latinIMELegacy.currentAutoCapsState,
                switcher.keyboard?.mId?.mKeyboardLayoutSetName,
                null
            )
        }

        settingsRefreshRequired = false
    }

    private var isNavigationBarVisible = false
    private var imeBlurDrawable: ImeBlurBackgroundDrawable? = null
    private var appliedBlurRadius: Int = -1

    private fun computeDesiredImeWindowHeightPx(): Int {
        val currentSize = size.value ?: return -1
        val density = resources.displayMetrics.density
        val actionBarPx = if (colorScheme.isIOSLiquidGlass) {
            (44f * density).roundToInt()
        } else {
            sizingCalculator.calculateTotalActionBarHeightPx()
        }
        val gapPx = currentSize.padding.top.coerceAtLeast((4f * density).roundToInt())
        val baseNavPx = composeView?.let { getNavigationBarBottomInset(it) } ?: 0
        val navPx = if (colorScheme.isIOSLiquidGlass && baseNavPx > 0) {
            maxOf(baseNavPx + (10f * density).roundToInt(), (36f * density).roundToInt())
        } else {
            baseNavPx
        }
        val extraAboveKeyboardPx = if (uixManager.currWindowActionWindow.value != null && !uixManager.isMainKeyboardHidden) {
            val win = uixManager.currWindowActionWindow.value!!
            val bodyDp = win.fixedWindowHeight?.value ?: 112f
            val hasDockedHeaderBar = uixManager.isInputOverridden.value || (colorScheme.isIOSLiquidGlass && win.usesNormalActionBarWhenDocked)
            val barDp = if (hasDockedHeaderBar) (if (colorScheme.isIOSLiquidGlass) 44f else 40f) else 0f
            ((bodyDp + barDp) * density).roundToInt()
        } else {
            0
        }
        val kbAreaPx = if (colorScheme.isIOSLiquidGlass && inputViewHeight > 0) {
            inputViewHeight
        } else {
            currentSize.height
        }
        val computed = actionBarPx + gapPx + kbAreaPx + navPx + extraAboveKeyboardPx
        return if (colorScheme.isIOSLiquidGlass) {
            computed
        } else {
            computed.coerceAtLeast(uixManager.touchableHeight)
        }
    }

    private fun applyLiquidGlassWindowLayout(w: android.view.Window): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return -1
        w.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        val isFloating = size.value is FloatingKeyboardSize
        val isFullOverlay = isFloating || uixManager.isShowingActionEditor.value || isInputModal || uixManager.resizers.isResizing
        val desiredH = computeDesiredImeWindowHeightPx()
        if (colorScheme.isIOSLiquidGlass && !isFullOverlay && desiredH > 0) {
            val drawable = imeBlurDrawable ?: ImeBlurBackgroundDrawable().also { imeBlurDrawable = it }
            if (w.decorView.background !== drawable) {
                w.setBackgroundDrawable(drawable)
            }
            val attrs = w.attributes
            if (attrs.height != desiredH || attrs.gravity != Gravity.BOTTOM) {
                w.setGravity(Gravity.BOTTOM)
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, desiredH)
            }
            val blurDp = getSettingBlocking(KeyboardBgBlurSetting).coerceIn(0f, 1f) * 48f
            val blurPx = if (blurDp <= 0.5f) {
                0
            } else {
                (blurDp * resources.displayMetrics.density).roundToInt().coerceIn(1, 160)
            }
            if (appliedBlurRadius != blurPx) {
                appliedBlurRadius = blurPx
                w.setBackgroundBlurRadius(blurPx)
            }
            return desiredH
        } else {
            if (w.decorView.background === imeBlurDrawable) {
                w.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            }
            if (w.attributes.height != ViewGroup.LayoutParams.MATCH_PARENT) {
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            }
            if (appliedBlurRadius != 0) {
                appliedBlurRadius = 0
                w.setBackgroundBlurRadius(0)
            }
            return -1
        }
    }

    override fun onConfigureWindow(
        win: android.view.Window,
        isFullscreen: Boolean,
        isCandidatesOnly: Boolean
    ) {
        super.onConfigureWindow(win, isFullscreen, isCandidatesOnly)
        if (colorScheme.isIOSLiquidGlass) {
            applyLiquidGlassWindowLayout(win)
        }
    }

    fun updateLiquidGlassBlurRegion(
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        cornerRadiusPx: Float
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !colorScheme.isIOSLiquidGlass) return
        val w = window.window ?: return
        val desiredH = applyLiquidGlassWindowLayout(w)
        if (desiredH > 0) {
            val drawable = imeBlurDrawable ?: return
            val width = (right - left).coerceAtLeast(resources.displayMetrics.widthPixels)
            val changed = drawable.updateRegion(0, 0, width, desiredH, cornerRadiusPx, colorScheme.isDark)
            if (changed) {
                w.decorView.invalidateOutline()
            }
        }
    }

    fun updateNavigationBarVisibility(visible: Boolean? = null) {
        if(visible != null) isNavigationBarVisible = visible

        if(SupportsNavbarExtension) {
            val isFloating = size.value is FloatingKeyboardSize

            val color = (colorScheme.navigationBarColor ?: colorScheme.keyboardSurface)

            val colorToUse = when {
                isFloating -> Color.BLACK
                else -> (colorScheme.navigationBarColorForTransparency ?: color).toArgb()
            } and 0x00FFFFFF

            window.window?.let { window ->
                if(UseTransparentNavbar) {
                    applyWindowColors(window, colorToUse, statusBar = false)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        window.setNavigationBarContrastEnforced(isFloating)
                    }

                    WindowCompat.setDecorFitsSystemWindows(window, false)
                } else {
                    applyWindowColors(window, color.toArgb(), statusBar = false)
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    applyLiquidGlassWindowLayout(window)
                } else if (colorScheme.isIOSLiquidGlass) {
                    window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                }
            }
        } else {
            val color = colorScheme.navigationBarColor?.toArgb() ?: drawableProvider?.keyboardColor

            window.window?.let { window ->
                if(color == null || !isNavigationBarVisible) {
                    applyWindowColors(window, Color.TRANSPARENT, statusBar = false)
                } else {
                    applyWindowColors(window, color, statusBar = false)
                }
            }
        }
    }

    private fun updateDrawableProvider(colorScheme: KeyboardColorScheme) {
        activeColorScheme.value = colorScheme
        drawableProvider = BasicThemeProvider(this, colorScheme)

        updateNavigationBarVisibility()
        uixManager.onColorSchemeChanged()
    }

    override fun getDrawableProvider(): DynamicThemeProvider {
        return drawableProvider ?: BasicThemeProvider(this, colorScheme).let {
            drawableProvider = it
            it
        }
    }

    private fun updateColorsIfDynamicChanged() {
        if(activeThemeOption?.dynamic == true) {
            val currColors = colorScheme
            val nextColors = activeThemeOption!!.obtainColors(this)

            if(currColors.differsFrom(nextColors)) {
                updateDrawableProvider(nextColors)
                recreateKeyboard()
                return
            }
        }

        // TODO: Verify this actually fixes anything
        if(drawableProvider?.displayDpi != resources.displayMetrics.densityDpi) {
            updateDrawableProvider(colorScheme)
            recreateKeyboard()
            return
        }
    }

    private fun onSizeMaybeUpdated() {
        if(sizingCalculator.didMaybeChange(size.value)) {
            onSizeUpdated()
        }
    }

    fun onSizeUpdated() {
        val newSize = calculateSize() ?: return
        val shouldInvalidateKeyboard = size.value?.let { oldSize ->
            when {
                oldSize is FloatingKeyboardSize && newSize is FloatingKeyboardSize -> {
                    oldSize.width != newSize.width || oldSize.height != newSize.height
                }
                else -> !newSize.dimensionsSameAs(oldSize)
            }
        } ?: true

        size.value = newSize

        if(shouldInvalidateKeyboard) {
            invalidateKeyboard(true)
            updateNavigationBarVisibility()
        }
    }

    fun invalidateKeyboard(refreshSettings: Boolean = false) {
        if(destroying) return
        size.value = calculateSize()
        updateNavigationBarVisibility()
        settingsRefreshRequired = settingsRefreshRequired || refreshSettings

        if(!uixManager.isMainKeyboardHidden) {
            recreateKeyboard()
        } else {
            pendingRecreateKeyboard = true
        }
    }

    // Called by UixManager when the intention is to subsequently call LegacyKeyboardView with hidden=false
    // Maybe this can be changed to LaunchedEffect
    fun onKeyboardShown() {
        val switcher = latinIMELegacy.mKeyboardSwitcher
        if (pendingRecreateKeyboard || switcher?.keyboard == null) {
            pendingRecreateKeyboard = false
            recreateKeyboard()
        }
        switcher?.mainKeyboardView?.let { kbView ->
            kbView.visibility = View.VISIBLE
            kbView.requestLayout()
            kbView.invalidateAllKeys()
            kbView.invalidate()
            kbView.post {
                kbView.requestLayout()
                kbView.invalidateAllKeys()
                kbView.invalidate()
            }
        }
    }

    private var currentSubtype = ""

    val jobs = mutableListOf<Job>()
    private fun launchJob(task: suspend CoroutineScope.() -> Unit) {
        jobs.add(lifecycleScope.launch(block = task))
    }

    private fun stopJobs() {
        jobs.forEach { it.cancel() }
        jobs.clear()
    }

    private var unlockReceiver = UnlockedBroadcastReceiver { onDeviceUnlocked() }

    override fun onCreate() {
        SfProFonts.init(applicationContext)
        super.onCreate()

        UserBinaryDictionary.resetUserDictionariesRequiringRecreation()

        CanThrowIfDebug = isDirectBootUnlocked

        JniUtils.loadNativeLibrary()

        LayoutManager.init(this)

        DataStoreHelper.init(this)

        val filter = IntentFilter(Intent.ACTION_USER_UNLOCKED)
        registerReceiver(unlockReceiver, filter)

        Subtypes.addDefaultSubtypesIfNecessary(this)

        getSettingBlocking(THEME_KEY).let {
            val themeOption = getThemeOption(this, it).orDefault(this@LatinIME)

            activeThemeOption = themeOption
            activeColorScheme.value = themeOption.obtainColors(this@LatinIME)
        }

        imeManager.onCreate()
        latinIMELegacy.onCreate()

        scheduleUpdateCheckingJob(this)
        launchJob { uixManager.showUpdateNoticeIfNeeded() }

        launchJob {
            getSettingFlow(THEME_KEY).collect {
                DataStoreHelper.refresh(this@LatinIME)
                val themeOption = getThemeOption(this@LatinIME, it).orDefault(this@LatinIME)

                activeThemeOption = themeOption
                activeColorScheme.value = themeOption.obtainColors(this@LatinIME)

                updateDrawableProvider(activeColorScheme.value)
                invalidateKeyboard()
            }
        }

        launchJob {
            combine<Any, Unit>(
                getSettingFlow(HiddenKeysSetting),
                getSettingFlow(KeyBordersSetting),
                getSettingFlow(KeyHintsSetting),
                getSettingFlow(KeyHintsOpacitySetting),
                getSettingFlow(KeyboardBgOpacitySetting),
                getSettingFlow(KeyboardBgBlurSetting),
                getSettingFlow(KeyBgOpacitySetting),
                getSettingFlow(KeyFrostRimSetting),
                getSettingFlow(KeyFontWeightSetting),
                getSettingFlow(KeyFontSizeSetting)
            ) { _ -> }.collect {
                    DataStoreHelper.refresh(this@LatinIME)
                    drawableProvider?.let { provider ->
                        if(provider is BasicThemeProvider) {
                            activeThemeOption?.obtainColors?.let { f ->
                                updateDrawableProvider(f(this@LatinIME))
                                invalidateKeyboard()
                            }
                        }
                    }
                    window.window?.let { win ->
                        if (colorScheme.isIOSLiquidGlass) {
                            applyLiquidGlassWindowLayout(win)
                        }
                    }
                }
        }

        launchJob {
            val onNewSubtype: suspend (String) -> Unit = {
                val activeSubtype = it.ifEmpty {
                    getSettingBlocking(SubtypesSetting).firstOrNull()
                }

                if(activeSubtype != null && activeSubtype != currentSubtype) {
                    withContext(Dispatchers.Main) {
                        changeSubtype(activeSubtype)
                    }
                }
            }

            onNewSubtype(getSetting(ActiveSubtype))

            dataStore.data.collect {
                onNewSubtype(it[ActiveSubtype.key] ?: ActiveSubtype.default)
            }
        }

        launchJob {
            getSettingFlow(SubtypesSetting).collect {
                Subtypes.updateLanguageOnSpaceBarVisibility(this@LatinIME)
            }
        }

        launchJob {
            dataStore.data.collect {
                CrashLoggingApplication.logPreferences(it)
            }
        }

        // Listen to size changes
        launchJob {
            val prev: MutableMap<KeyboardSizeSettingKind, String?> =
                KeyboardSizeSettingKind.entries.associateWith { null }.toMutableMap()

            dataStore.data.collect { data ->
                prev.keys.toList().forEach {
                    if(data[KeyboardSettings[it]!!.key] != prev[it]) {
                        prev[it] = data[KeyboardSettings[it]!!.key]
                        onSizeUpdated()
                    }
                }
            }
        }

        uixManager.onCreate()

        Settings.getInstance().settingsChangedListeners.add { oldSettings, newSettings ->
            val differs = oldSettings == null
                    || (oldSettings.mActionKeyId != newSettings.mActionKeyId)
                    || (oldSettings.mShowsActionKey != newSettings.mShowsActionKey)
                    || (oldSettings.mShowCommaKey != newSettings.mShowCommaKey)
                    || (oldSettings.mShowPeriodKey != newSettings.mShowPeriodKey)
                    || (oldSettings.mSpacebarHoldMode != newSettings.mSpacebarHoldMode)
                    || (oldSettings.mSpacebarSwipeMode != newSettings.mSpacebarSwipeMode)

            if (differs) {
                invalidateKeyboard(refreshSettings = true)
            }
        }

        launchJob {
            GlobalIMEMessage.collect { message ->
                if (message == IMEMessage.ReloadResources) {
                    DataStoreHelper.refresh(this@LatinIME)
                    withContext(Dispatchers.Main) {
                        Settings.getInstance().onSharedPreferenceChanged(null, "")
                        latinIMELegacy.loadSettings()
                        val themeOption = getThemeOption(this@LatinIME, getSetting(THEME_KEY)).orDefault(this@LatinIME)
                        activeThemeOption = themeOption
                        activeColorScheme.value = themeOption.obtainColors(this@LatinIME)
                        updateDrawableProvider(activeColorScheme.value)
                        window.window?.let { win ->
                            if (colorScheme.isIOSLiquidGlass) {
                                applyLiquidGlassWindowLayout(win)
                            }
                        }
                        invalidateKeyboard(refreshSettings = true)
                    }
                }
            }
        }
    }

    fun changeSubtype(subtypeString: String) {
        if(currentSubtype == subtypeString) return
        currentSubtype = subtypeString

        val subtype = Subtypes.convertToSubtype(subtypeString)
        changeInputMethodSubtype(subtype)
        uixManager.updateLocale(Subtypes.getLocale(subtype))
    }

    private var destroying = false
    override fun onDestroy() {
        destroying = true
        unregisterReceiver(unlockReceiver)
        stopJobs()
        viewModelStore.clear()
        uixManager.onDestroy()
        trackpadController.destroy()
        imeManager.onDestroy()
        Settings.getInstance().settingsChangedListeners.clear()
        latinIMELegacy.onDestroy()
        super.onDestroy()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        Log.w("LatinIME", "Configuration changed")
        size.value = calculateSize()
        updateNavigationBarVisibility()
        latinIMELegacy.onConfigurationChanged(newConfig)
        super.onConfigurationChanged(newConfig)
        uixManager.updateLocaleOnCfgChanged()
    }

    override fun onInitializeInterface() {
        latinIMELegacy.onInitializeInterface()
    }

    private var legacyInputView: MutableState<View?> = mutableStateOf(null)
    override fun onCreateInputView(): View {
        val composeView = super.onCreateInputView()

        legacyInputView.value = latinIMELegacy.onCreateInputView()
        latinIMELegacy.setComposeInputView(composeView)

        uixManager.setContent()

        // Due to annoying Android animation nonsense, we may never receive a notification of the
        // correct insets, a 250ms delay to recheck is the best solution I could come up with
        window.window?.decorView?.setOnApplyWindowInsetsListener { v, insets ->
            window.window!!.decorView.post { onSizeUpdated() }
            window.window!!.decorView.postDelayed({ onSizeMaybeUpdated() }, 250L)
            v.onApplyWindowInsets(insets)
        }

        return composeView
    }

    private var inputViewHeight: Int = -1

    fun getInputViewHeight(): Int = inputViewHeight
    fun getViewHeight(): Int = maxOf(composeView?.height ?: 0, resources.displayMetrics.heightPixels)
    fun getViewWidth(): Int = composeView?.width ?: resources.displayMetrics.widthPixels

    private var isInputModal = false
    fun setInputModal(to: Boolean) {
        isInputModal = to
    }

    // The keyboard view really doesn't like being detached, so it's always
    // shown, but resized to 0 if an action window is open
    @Composable
    internal fun LegacyKeyboardView(modifier: Modifier, hidden: Boolean) {
        val modifier = if(hidden) {
            modifier
                .clipToBounds()
                .size(0.dp)
        } else {
            modifier.onSizeChanged {
                if (it.height > 0 && inputViewHeight != it.height) {
                    inputViewHeight = it.height
                    composeView?.post { updateNavigationBarVisibility() }
                }
                if (it.width > 0 && it.height > 0) {
                    val kbView = legacyInputView.value?.findViewById<MainKeyboardView>(R.id.keyboard_view)
                    kbView?.let { v ->
                        v.invalidateAllKeys()
                        v.invalidate()
                    }
                }
            }
        }.safeKeyboardPadding()

        val legacyInputView = legacyInputView.value
        key(legacyInputView) {
            AndroidView(factory = {
                legacyInputView!!.also {
                    if(it.parent != null) (it.parent as ViewGroup).removeView(it)
                }
            }, update = { view ->
                if (!hidden) {
                    view.visibility = View.VISIBLE
                    val kbView = view.findViewById<MainKeyboardView>(R.id.keyboard_view)
                    if (kbView != null) {
                        kbView.visibility = View.VISIBLE
                        if (kbView.keyboard == null) {
                            latinIMELegacy.mKeyboardSwitcher.loadKeyboard(
                                currentInputEditorInfo ?: getBaseInputEditorInfo() ?: EditorInfo(),
                                latinIMELegacy.mSettings.current,
                                latinIMELegacy.currentAutoCapsState
                            )
                        }
                        kbView.requestLayout()
                        kbView.invalidateAllKeys()
                        kbView.invalidate()
                        view.post {
                            kbView.requestLayout()
                            kbView.invalidateAllKeys()
                            kbView.invalidate()
                        }
                    }
                    view.requestLayout()
                }
            }, modifier = modifier, onRelease = {
                val view = it as InputView
                // Only deallocate/strip children when this InputView has been replaced or
                // the service is destroying; Compose may otherwise re-create AndroidViewHolder
                // for the still-active legacyInputView across container transitions.
                if (destroying || view !== this@LatinIME.legacyInputView.value) {
                    view.deallocateMemory()
                    view.removeAllViews()
                }
            })
        }
    }

    // necessary for when KeyboardSwitcher updates the theme
    fun updateLegacyView(newView: View) {
        legacyInputView.value = newView
        composeView?.let {
            latinIMELegacy.setComposeInputView(it)
        }

        latinIMELegacy.setInputView(newView)
    }

    override fun setInputView(view: View?) {
        super.setInputView(view)

        composeView?.let {
            latinIMELegacy.setComposeInputView(it)
        }

        latinIMELegacy.setInputView(legacyInputView.value)
    }

    override fun setCandidatesView(view: View?) {
        return latinIMELegacy.setCandidatesView(view)
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        latinIMELegacy.onStartInput(attribute, restarting)
        uixManager.inputStarted(attribute)
        //imeManager.onStartInput() // TODO: Is this call needed or not?
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        onSizeMaybeUpdated()
        imeManager.onStartInput()
        latinIMELegacy.onStartInputView(info, restarting)
        if (colorScheme.isIOSLiquidGlass) {
            window.window?.let { applyLiquidGlassWindowLayout(it) }
        }
        trackpadController.onStartInputView()
        lifecycleScope.launch { uixManager.showUpdateNoticeIfNeeded() }
        updateColorsIfDynamicChanged()
        uixManager.updateEmojiTranslationsIfNeeded()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        trackpadController.resetInputState()
        latinIMELegacy.onFinishInputView(finishingInput)
        uixManager.onInputFinishing()
        imeManager.onFinishInput()
    }

    override fun onFinishInput() {
        super.onFinishInput()
        trackpadController.resetInputState()
        latinIMELegacy.onFinishInput()
        uixManager.onInputFinishing()
    }

    private fun changeInputMethodSubtype(newSubtype: InputMethodSubtype?) {
        latinIMELegacy.onCurrentInputMethodSubtypeChanged(newSubtype)
    }

    override fun onWindowShown() {
        super.onWindowShown()
        latinIMELegacy.onWindowShown()
        updateColorsIfDynamicChanged()
        updateNavigationBarVisibility()
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        trackpadController.onTrackpadEnd(commit = false)
        latinIMELegacy.onWindowHidden()
        uixManager.onInputFinishing()
    }

    override fun onUpdateCursorAnchorInfo(cursorAnchorInfo: CursorAnchorInfo?) {
        super.onUpdateCursorAnchorInfo(cursorAnchorInfo)
        trackpadController.onUpdateCursorAnchorInfo(cursorAnchorInfo)
    }

    fun onTrackpadStart() {
        trackpadController.onTrackpadStart()
    }

    fun onTrackpadMove(dxPx: Float, dyPx: Float, dtMs: Long) {
        trackpadController.onTrackpadMove(dxPx, dyPx, dtMs)
    }

    fun onTrackpadEnd(commit: Boolean) {
        trackpadController.onTrackpadEnd(commit)
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(
            oldSelStart,
            oldSelEnd,
            newSelStart,
            newSelEnd,
            candidatesStart,
            candidatesEnd
        )

        latinIMELegacy.onUpdateSelection(
            oldSelStart,
            oldSelEnd,
            newSelStart,
            newSelEnd,
            candidatesStart,
            candidatesEnd
        )

        uixManager.updateSelectionState(newSelStart != newSelEnd)
    }

    override fun onExtractedTextClicked() {
        latinIMELegacy.onExtractedTextClicked()
        super.onExtractedTextClicked()
    }

    override fun onExtractedCursorMovement(dx: Int, dy: Int) {
        latinIMELegacy.onExtractedCursorMovement(dx, dy)
        super.onExtractedCursorMovement(dx, dy)
    }

    override fun hideWindow() {
        latinIMELegacy.hideWindow()
        super.hideWindow()
    }

    override fun onDisplayCompletions(completions: Array<out CompletionInfo>?) {

    }

    private var cachedNavBarBottomPx: Int = 0

    fun getNavigationBarBottomInset(view: View): Int {
        val windowInsets: WindowInsetsCompat? = ViewCompat.getRootWindowInsets(view)
        if (windowInsets != null) {
            val sysBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            val sysBarsIgnoringVis = windowInsets.getInsetsIgnoringVisibility(WindowInsetsCompat.Type.systemBars()).bottom
            val resolved = maxOf(sysBars, sysBarsIgnoringVis)
            if (resolved > 0) {
                cachedNavBarBottomPx = resolved
            }
            return if (resolved > 0) resolved else cachedNavBarBottomPx
        }
        return cachedNavBarBottomPx
    }

    override fun onComputeInsets(outInsets: Insets?) {
        // This method may be called before {@link #setInputView(View)}.
        if (legacyInputView.value == null || composeView == null) {
            return
        }

        val viewHeight = composeView!!.height
        val size = size.value ?: return
        latinIMELegacy.setInsets(outInsets!!.apply {
            when(size) {
                is FloatingKeyboardSize -> {
                    val bottomInset = getNavigationBarBottomInset(composeView!!)
                    val height = uixManager.touchableHeight

                    val left   = uixManager.floatingPosition.x.toInt()
                    val right  = (uixManager.floatingPosition.x + size.width).roundToInt()
                    val top    = uixManager.floatingPosition.y.toInt() - uixManager.extraTopTouchHeight
                    val bottom = (uixManager.floatingPosition.y + height).roundToInt()

                    touchableInsets = Insets.TOUCHABLE_INSETS_REGION
                    touchableRegion.set(left, top, right, bottom)
                    contentTopInsets = viewHeight - bottomInset
                    visibleTopInsets = viewHeight - bottomInset
                }
                else -> {
                    touchableInsets = Insets.TOUCHABLE_INSETS_VISIBLE

                    val touchableHeight = uixManager.touchableHeight
                    val topInset = if (touchableHeight > 0 && viewHeight <= touchableHeight + 4) {
                        0
                    } else if(touchableHeight < 1 || touchableHeight >= viewHeight - 1) {
                        val actionBarHeight = sizingCalculator.calculateTotalActionBarHeightPx()

                        viewHeight - size.height - actionBarHeight
                    } else {
                        viewHeight - touchableHeight
                    }

                    contentTopInsets = topInset
                    visibleTopInsets = topInset - uixManager.extraTopTouchHeight
                }
            }

            if(isInputModal || latinIMELegacy.mKeyboardSwitcher?.isShowingMoreKeysPanel == true) {
                touchableInsets = Insets.TOUCHABLE_INSETS_REGION
                touchableRegion.set(0, 0, composeView!!.width, composeView!!.height)
            }
        })
    }

    override fun onShowInputRequested(flags: Int, configChange: Boolean): Boolean {
        return latinIMELegacy.onShowInputRequested(
            flags,
            configChange
        ) || super.onShowInputRequested(flags, configChange)
    }

    override fun onEvaluateInputViewShown(): Boolean {
        return latinIMELegacy.onEvaluateInputViewShown()
                || super.onEvaluateInputViewShown()
                || !getSetting(HideKeyboardWhenHardKeyboardConnected)
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        // TODO: Revisit fullscreen mode
        return false //latinIMELegacy.onEvaluateFullscreenMode(super.onEvaluateFullscreenMode())
    }

    override fun updateFullscreenMode() {
        super.updateFullscreenMode()
        latinIMELegacy.updateFullscreenMode()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return latinIMELegacy.onKeyDown(keyCode, event) || super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        return latinIMELegacy.onKeyUp(keyCode, event) || super.onKeyUp(keyCode, event)
    }

    override fun updateVisibility(shouldShowSuggestionsStrip: Boolean, fullscreenMode: Boolean) {
        uixManager.updateVisibility(shouldShowSuggestionsStrip, fullscreenMode)
    }

    override fun setSuggestions(
        suggestedWords: SuggestedWords,
        rtlSubtype: Boolean,
        cfg: ExpandableSuggestionBarConfiguration
    ) {
        uixManager.setSuggestions(suggestedWords, rtlSubtype, cfg)

        // Cache the auto-correction in accessibility code so we can speak it if the user
        // touches a key that will insert it.
        AccessibilityUtils.getInstance().setAutoCorrection(suggestedWords)
    }

    override fun onLowMemory() {
        super.onLowMemory()
        uixManager.cleanUpPersistentStates()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        uixManager.cleanUpPersistentStates()
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreateInlineSuggestionsRequest(uiExtras: Bundle): InlineSuggestionsRequest? {
        return createInlineSuggestionsRequest(this, colorScheme)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onInlineSuggestionsResponse(response: InlineSuggestionsResponse): Boolean {
        return uixManager.onInlineSuggestionsResponse(response)
    }

    fun requestForgetWord(suggestedWordInfo: SuggestedWordInfo) {
        uixManager.requestForgetWord(suggestedWordInfo)
    }

    fun blacklistWord(suggestedWordInfo: SuggestedWordInfo?) = lifecycleScope.launch {
        val word = suggestedWordInfo?.mWord
        if(word != null) {
            SuggestionBlacklist.addToBlacklistSetting(this@LatinIME, word)

            val settings = Settings.getInstance().current
            imeManager.getActiveIME(settings).let { ime ->
                if (ime is WordLearner) {
                    SuggestionBlacklist.getCapitalVariants(word, settings.mLocale).forEach {
                        ime.removeFromHistory(
                            it,
                            NgramContext.EMPTY_PREV_WORDS_INFO,
                            -1,
                            Constants.NOT_A_CODE
                        )
                    }
                }

                withContext(Dispatchers.Main) {
                    ime.requestSuggestionRefresh()
                }
            }
        }
    }

    fun rememberEmojiSuggestion(suggestion: SuggestedWordInfo) {
        if(suggestion.mKindAndFlags == SuggestedWordInfo.KIND_EMOJI_SUGGESTION) {
            lifecycleScope.launch {
                withContext(Dispatchers.Default) {
                    useEmoji(suggestion.mWord)
                }
            }
        }
    }

    private var overrideInputConnection: InputConnection? = null
    private var overrideEditorInfo: EditorInfo? = null
    fun overrideInputConnection(to: InputConnection?, editorInfo: EditorInfo?) {
        if(to == this.overrideInputConnection && editorInfo == overrideEditorInfo) return

        imeManager.onFinishInput()
        this.overrideInputConnection = to
        this.overrideEditorInfo = editorInfo

        latinIMELegacy.loadSettings()

        imeManager.onStartInput()

        val currentIC = currentInputConnection
        currentIC?.requestCursorUpdates(InputConnection.CURSOR_UPDATE_IMMEDIATE)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            super.getCurrentInputConnection()?.setImeConsumesInput(to != null)
        }
    }

    val isInputConnectionOverridden
        get() = overrideInputConnection != null

    val inputConnectionOverridenWithSuggestions
        get() = isInputConnectionOverridden && overrideEditorInfo?.let {
            !it.privateImeOptions.contains("org.futo.inputmethod.latin.NoSuggestions=1")
        } ?: false

    override fun getCurrentInputConnection(): InputConnection? {
        return overrideInputConnection ?: super.getCurrentInputConnection()
    }

    override fun getCurrentInputEditorInfo(): EditorInfo? {
        return overrideEditorInfo ?: super.getCurrentInputEditorInfo()
    }

    fun getBaseInputConnection(): InputConnection? {
        return super.getCurrentInputConnection()
    }

    fun getBaseInputEditorInfo(): EditorInfo? {
        return super.getCurrentInputEditorInfo()
    }

    private fun onDeviceUnlocked() {
        forceUnlockDatastore(this)

        Log.i("LatinIME", "Device has been unlocked, reloading settings")

        // Every place that called getDefaultSharedPreferences now needs to be refreshed or call it again
        UserBinaryDictionary.resetUserDictionariesRequiringRecreation()

        // Mainly Settings singleton needs to be refreshed
        Settings.init(applicationContext)
        Settings.getInstance().onSharedPreferenceChanged(null /* unused */, "")
        latinIMELegacy.loadSettings()
        recreateKeyboard()

        imeManager.onDeviceUnlocked()

        uixManager.onPersistentStatesUnlocked()

        CanThrowIfDebug = true

        // TODO: Spell checker service
    }

    /// Switch to voice IME or to internal one if it's no longer present.
    fun trySwitchToShortcutIMEorInternal() {
        if(!latinIMELegacy.mRichImm.switchToShortcutIme(this)) {
            uixManager.activateInternalVoiceIME()
        }
    }

    override val foldState: FoldingOptions
        get() = uixManager.foldingOptions.value

    override val currentSizeState: KeyboardSizeSettingKind
        get() = when {
            (foldState.feature != null && isFoldableInnerDisplayAllowed()) ->
                KeyboardSizeSettingKind.FoldableInnerDisplay

            resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE ->
                KeyboardSizeSettingKind.Landscape

            else ->
                KeyboardSizeSettingKind.Portrait
        }
}