package org.futo.inputmethod.v2keyboard

import android.view.inputmethod.EditorInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.futo.inputmethod.keyboard.KeyConsts
import org.futo.inputmethod.keyboard.KeyboardId
import org.futo.inputmethod.keyboard.internal.KeyboardIconsSet
import org.futo.inputmethod.keyboard.internal.KeyboardLayoutKind
import org.futo.inputmethod.keyboard.internal.KeyboardParams
import org.futo.inputmethod.latin.common.Constants
import org.futo.inputmethod.latin.uix.actions.AllActionKeys
import org.futo.inputmethod.latin.uix.actions.AllActions
import org.futo.inputmethod.latin.utils.InputTypeUtils

val FunctionalAttributes = KeyAttributes(
    width = KeyWidth.FunctionalKey,
    style = KeyVisualStyle.Functional,
    anchored = true,
    showPopup = false,
    moreKeyMode = MoreKeyMode.OnlyExplicit,
    labelFlags = LabelFlags(followKeyLetterRatio = false, followKeyLargeLetterRatio = false, followKeyLabelRatio = false)
)

private val ShiftMoreKeys = listOf("!noPanelAutoMoreKey!", " |!code/key_capslock")


interface TemplatedKey : AbstractKey {
    val templateKey: Key

    override fun countsToKeyCoordinate(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard
    ): Boolean = templateKey.countsToKeyCoordinate(params, row, keyboard)

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? = templateKey.computeData(params, row, keyboard, coordinate)
}

@Serializable
@SerialName("shift")
data class ShiftKey(
    val attributes: KeyAttributes = KeyAttributes()
): TemplatedKey {
    override val templateKey: Key = CaseSelector(
        normal = BaseKey(
            spec = "!icon/shift_key|!code/key_shift",
            moreKeys = ShiftMoreKeys,
            attributes = attributes + FunctionalAttributes,
        ),

        shifted = BaseKey(
            spec = "!icon/shift_key_shifted|!code/key_shift",
            moreKeys = ShiftMoreKeys,
            attributes = KeyAttributes(style = KeyVisualStyle.StickyOn) + attributes + FunctionalAttributes
        ),

        shiftLocked = BaseKey(
            spec = "!icon/shift_key_locked|!code/key_shift",
            moreKeys = ShiftMoreKeys,
            attributes = KeyAttributes(style = KeyVisualStyle.StickyOn) + attributes + FunctionalAttributes
        ),

        symbols = BaseKey(
            spec = "=\\<|!code/key_shift",
            attributes = attributes + FunctionalAttributes
        ),

        symbolsShifted = BaseKey(
            spec = "?123|!code/key_shift",
            attributes = attributes + FunctionalAttributes
        )
    )
}
val TemplateShiftKey = ShiftKey()


@Serializable
@SerialName("delete")
data class DeleteKey(val attributes: KeyAttributes = KeyAttributes()) : TemplatedKey {
    override val templateKey: Key = BaseKey(
        spec = "!icon/delete_key|!code/key_delete",
        attributes = KeyAttributes(repeatableEnabled = true) + attributes + FunctionalAttributes
    )
}
val TemplateDeleteKey = DeleteKey()

@Serializable
@SerialName("symbols")
data class SymbolsKey(val attributes: KeyAttributes = KeyAttributes()) : TemplatedKey {
    override val templateKey: Key = BaseKey(
        spec = "123|!code/key_switch_alpha_symbol",
        attributes = attributes + FunctionalAttributes
    )

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? {
        val data = super.computeData(params, row, keyboard, coordinate) ?: return null
        if (this.attributes.width != null) return data

        val hasLeftExtraKey = params.mId.mBottomEmojiKeyEnabled ||
            (params.mId.mShowCommaKey && isStandardBottomBarMode(params.mId.mMode))
        val isDefaultCompactBottomRow =
            row.keys == DefaultBottomRow.keys &&
            !hasLeftExtraKey &&
            !keyboard.useZWNJKey &&
            params.mId.mMode != KeyboardId.MODE_URL &&
            params.mId.mMode != KeyboardId.MODE_EMAIL &&
            params.mId.mMode != KeyboardId.MODE_DATE &&
            params.mId.mMode != KeyboardId.MODE_TIME &&
            params.mId.mMode != KeyboardId.MODE_DATETIME

        return if (isDefaultCompactBottomRow) {
            data.copy(width = KeyWidth.Custom1)
        } else {
            data
        }
    }
}
val TemplateSymbolsKey = SymbolsKey()

@Serializable
@SerialName("alphabet")
data class AlphabetKey(val attributes: KeyAttributes = KeyAttributes()) : TemplatedKey {
    override val templateKey: Key = BaseKey(
        spec = "ABC|!code/key_switch_alpha_symbol",
        attributes = attributes + FunctionalAttributes
    )
}
val TemplateAlphabetKey = AlphabetKey()


@Serializable
@SerialName("number")
data class NumberKey(val attributes: KeyAttributes = KeyAttributes()) : TemplatedKey {
    override val templateKey: Key = BaseKey(
        spec = "!icon/numpad|!code/key_to_number_layout",
        attributes = KeyAttributes(showPopup = false, style = KeyVisualStyle.Normal, width = KeyWidth.Regular) + attributes
    )
}
val TemplateNumberKey = NumberKey()

@Serializable
@SerialName("space")
data class SpaceKey(val attributes: KeyAttributes = KeyAttributes()) : TemplatedKey {
    override val templateKey: Key = BaseKey(
        spec = "!icon/space_key|!code/key_space",
        attributes = attributes + KeyAttributes(
            width = KeyWidth.Grow,
            style = KeyVisualStyle.Spacebar,
            showPopup = false,
            longPressEnabled = true,
            moreKeyMode = MoreKeyMode.OnlyExplicit
        )
    )

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? {
        val data = super.computeData(params, row, keyboard, coordinate) ?: return null
        val kind = params.mId.mElement.kind
        val isNumPad = kind == KeyboardLayoutKind.Number || kind == KeyboardLayoutKind.NumberBasic || kind == KeyboardLayoutKind.Phone
        if (data.icon == KeyboardIconsSet.NAME_SPACE_KEY && !isNumPad) {
            return data.copy(
                label = "",
                icon = ""
            )
        }
        return data
    }
}
val TemplateSpaceKey = SpaceKey()


@Serializable
@SerialName("alt")
data class AltLayoutKey(val idx: Int, val attributes: KeyAttributes = KeyAttributes()) : TemplatedKey {
    init {
        if(idx !in 0..2) throw IllegalArgumentException("Alt layout key can only be in [0, 1, 2]")
    }

    override val templateKey: Key = BaseKey(
        spec = "$idx|!code/key_to_alt_${idx}_layout",
        attributes = attributes + FunctionalAttributes
    )
}
val TemplateAlt0Key = AltLayoutKey(0)
val TemplateAlt1Key = AltLayoutKey(1)
val TemplateAlt2Key = AltLayoutKey(2)

@Serializable
@SerialName("enter")
data class EnterKey(
    val attributes: KeyAttributes = KeyAttributes(width = KeyWidth.Custom1)
) : AbstractKey {
    override fun countsToKeyCoordinate(params: KeyboardParams, row: Row, keyboard: Keyboard): Boolean = false
    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData {
        val attributes = attributes.getEffectiveAttributes(row, keyboard)

        val isShifted = params.mId.mElement.kind == KeyboardLayoutKind.Symbols
        val hasOptionToMultiLine =
            params.mId.isMultiLine && params.mId.imeAction() != EditorInfo.IME_ACTION_NONE
                    && !params.mId.passwordInput()
        val useShiftEnter = isShifted && hasOptionToMultiLine

        val imeAction = params.mId.imeAction()
        val isRegularReturn = useShiftEnter ||
                imeAction == EditorInfo.IME_ACTION_UNSPECIFIED ||
                imeAction == EditorInfo.IME_ACTION_NONE

        val (label, icon) = if (isRegularReturn) {
            "" to KeyboardIconsSet.NAME_ENTER_KEY
        } else when (imeAction) {
            EditorInfo.IME_ACTION_GO -> "" to KeyboardIconsSet.NAME_GO_KEY
            EditorInfo.IME_ACTION_SEARCH -> "" to KeyboardIconsSet.NAME_SEARCH_KEY
            EditorInfo.IME_ACTION_SEND -> "" to KeyboardIconsSet.NAME_SEND_KEY
            EditorInfo.IME_ACTION_NEXT -> "" to KeyboardIconsSet.NAME_NEXT_KEY
            EditorInfo.IME_ACTION_DONE -> "" to KeyboardIconsSet.NAME_DONE_KEY
            EditorInfo.IME_ACTION_PREVIOUS -> "" to KeyboardIconsSet.NAME_PREVIOUS_KEY
            InputTypeUtils.IME_ACTION_CUSTOM_LABEL -> "" to KeyboardIconsSet.NAME_DONE_KEY
            else -> "" to KeyboardIconsSet.NAME_ENTER_KEY
        }

        val visualStyle = if (isRegularReturn) {
            KeyVisualStyle.Functional
        } else {
            KeyVisualStyle.Action
        }

        val code = if (useShiftEnter)
            Constants.CODE_SHIFT_ENTER
        else
            Constants.CODE_ENTER

        val moreKeys = when {
            // When IME action is overriding normal enter, show the option for shift+enter
            hasOptionToMultiLine && !useShiftEnter ->
                "!text/keyspec_emoji_action_key_shift_enter"

            // Show navigation next/previous if necessary
            params.mId.navigateNext() || params.mId.navigatePrevious() ->
                "!text/keyspec_emoji_action_key_navigation"

            // Standard enter key actions
            else ->
                "!text/keyspec_emoji_action_key"
        }.let {
            MoreKeysBuilder(
                code = code,
                mode = attributes.moreKeyMode!!,
                coordinate = coordinate,
                row = row,
                keyboard = keyboard,
                params = params
            ).insertMoreKeys(it).build(false)
        }

        val hasRightTrailingKey = row.keys == DefaultBottomRow.keys && (
            keyboard.useZWNJKey ||
            hasBottomPeriodKey(params)
        )
        val effectiveEnterWidth = if (hasRightTrailingKey) {
            KeyWidth.FunctionalKey
        } else {
            attributes.width ?: KeyWidth.Custom1
        }

        return ComputedKeyData(
            label                 = label,
            code                  = code,
            outputText            = null,
            width                 = effectiveEnterWidth,
            icon                  = icon,
            style                 = visualStyle,
            anchored              = true,
            showPopup             = false,
            moreKeys              = moreKeys.specs,
            longPressEnabled      = true,
            repeatable            = false,
            moreKeyFlags          = moreKeys.flags,
            countsToKeyCoordinate = false,
            hint                  = " ",
            labelFlags            = if (label.isNotEmpty()) KeyConsts.LABEL_FLAGS_FOLLOW_KEY_LABEL_RATIO else 0
        )
    }
}

@Serializable
@SerialName("action")
data class ActionKey(
    val attributes: KeyAttributes = KeyAttributes(),
    val fallbackKey: Key? = null,
) : AbstractKey {
    override fun countsToKeyCoordinate(params: KeyboardParams, row: Row, keyboard: Keyboard): Boolean = false
    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? {
        if(!params.mId.mBottomEmojiKeyEnabled) {
            return fallbackKey?.computeData(params, row, keyboard, coordinate)
        }

        val requestedWidth = this.attributes.width
        val attributes = attributes.getEffectiveAttributes(row, keyboard)

        val rawActionId = params.mId.mBottomActionKeyId
        val rawAction = AllActions.getOrNull(rawActionId)
        val actionId = if (rawAction != null && rawAction.shownInEditor) {
            rawActionId
        } else {
            AllActionKeys.indexOf("emoji").coerceAtLeast(0)
        }
        val actionName = AllActionKeys[actionId]

        return ComputedKeyData(
            label                 = "",
            code                  = Constants.CODE_ACTION_0 + actionId,
            outputText            = null,
            width                 = requestedWidth ?: KeyWidth.Regular,
            icon                  = "action_$actionName",
            style                 = attributes.style ?: KeyVisualStyle.Functional,
            anchored              = true,
            showPopup             = false,
            moreKeys              = listOf(),
            longPressEnabled      = true,
            repeatable            = false,
            moreKeyFlags          = 0,
            countsToKeyCoordinate = false,
            hint                  = "",
            labelFlags            = 0
        )
    }
}

@Serializable
@SerialName("contextual")
data class ContextualKey(
    val attributes: KeyAttributes = KeyAttributes(),
    val fallbackKey: Key? = null
) : AbstractKey {
    val keys = mapOf(
        KeyboardId.MODE_EMAIL    to BaseKey(spec = "@", attributes = attributes + KeyAttributes(width = KeyWidth.Regular, style = KeyVisualStyle.Normal, moreKeyMode = MoreKeyMode.OnlyExplicit)),
        KeyboardId.MODE_URL      to BaseKey(spec = "/", attributes = attributes + KeyAttributes(width = KeyWidth.Regular, style = KeyVisualStyle.Normal, moreKeyMode = MoreKeyMode.OnlyExplicit)),
        KeyboardId.MODE_DATETIME to BaseKey(spec = "/", moreKeys = listOf(":"), hint = ":", attributes = attributes + KeyAttributes(width = KeyWidth.Regular, style = KeyVisualStyle.Normal, moreKeyMode = MoreKeyMode.OnlyExplicit)),
        KeyboardId.MODE_DATE     to BaseKey(spec = "/", attributes = attributes + KeyAttributes(width = KeyWidth.Regular, style = KeyVisualStyle.Normal, moreKeyMode = MoreKeyMode.OnlyExplicit)),
        KeyboardId.MODE_TIME     to BaseKey(spec = ":", attributes = attributes + KeyAttributes(width = KeyWidth.Regular, style = KeyVisualStyle.Normal, moreKeyMode = MoreKeyMode.OnlyExplicit)),
    )

    private fun selectKey(params: KeyboardParams, keyboard: Keyboard): Key? {
        val key = keys[params.mId.mMode] ?: fallbackKey

        return key
    }

    override fun countsToKeyCoordinate(params: KeyboardParams, row: Row, keyboard: Keyboard): Boolean {
        return selectKey(params, keyboard)?.countsToKeyCoordinate(params, row, keyboard) ?: false
    }

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? {
        return selectKey(params, keyboard)?.computeData(params, row, keyboard, coordinate)
    }
}

@Serializable
@SerialName("optionalzwnj")
data class OptionalZWNJKey(
    val attributes: KeyAttributes = KeyAttributes(),
    val fallbackKey: Key? = null
) : AbstractKey {
    private fun selectKey(params: KeyboardParams, keyboard: Keyboard): Key? {
        if(keyboard.useZWNJKey) return TemplateZWNJKey

        return fallbackKey
    }

    override fun countsToKeyCoordinate(params: KeyboardParams, row: Row, keyboard: Keyboard): Boolean {
        return selectKey(params, keyboard)?.countsToKeyCoordinate(params, row, keyboard) ?: false
    }

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? {
        return selectKey(params, keyboard)?.computeData(params, row, keyboard, coordinate)
    }
}

val TemplateEnterKey = EnterKey()
val TemplateActionKey = ActionKey()
val TemplateContextualKey = ContextualKey()
val TemplateGapKey = GapKey()
val TemplateZWNJKey = BaseKey(
    spec = "!icon/zwnj_key|\u200C",
    moreKeys = listOf("!icon/zwj_key|\u200D"),
    attributes = KeyAttributes(
        showPopup = false,
        moreKeyMode = MoreKeyMode.OnlyExplicit
    )
)
val TemplateOptionalZWNJKey = OptionalZWNJKey()

data class TemplateCurrencyKey(val currency: String) : AbstractKey {
    override fun countsToKeyCoordinate(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard
    ): Boolean = true

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? {
        val localeSymbol = params.mTextsSet.getText("keyspec_currency")
        val symbol = when {
            localeSymbol != currency -> currency
            else -> "$"
        }

        return BaseKey(
            spec = symbol,
            attributes = KeyAttributes(useKeySpecShortcut = false)
        ).computeData(params, row, keyboard, coordinate)
    }
}

internal fun isStandardBottomBarMode(mode: Int): Boolean =
    mode == KeyboardId.MODE_TEXT || mode == KeyboardId.MODE_IM

internal fun hasBottomContextualKey(mode: Int): Boolean =
    mode == KeyboardId.MODE_EMAIL ||
    mode == KeyboardId.MODE_URL ||
    mode == KeyboardId.MODE_DATETIME ||
    mode == KeyboardId.MODE_DATE ||
    mode == KeyboardId.MODE_TIME

internal fun hasBottomCommaKey(params: KeyboardParams): Boolean =
    params.mId.mShowCommaKey && isStandardBottomBarMode(params.mId.mMode)

internal fun hasBottomPeriodKey(params: KeyboardParams): Boolean =
    params.mId.mMode == KeyboardId.MODE_URL ||
    params.mId.mMode == KeyboardId.MODE_EMAIL ||
    (isStandardBottomBarMode(params.mId.mMode) && params.mId.mShowPeriodKey)

/**
 * Comma key shown after the 123 key in standard text modes when enabled for applicable languages.
 */
object TemplateCommaKey : AbstractKey {
    private val commaKey = BaseKey(
        spec = ",",
        moreKeys = listOf(";", "\"", "'", "(", ")", "-"),
        hint = " ",
        attributes = KeyAttributes(
            width = KeyWidth.Regular,
            style = KeyVisualStyle.Normal,
            showPopup = true,
            moreKeyMode = MoreKeyMode.OnlyExplicit
        )
    )

    override fun countsToKeyCoordinate(params: KeyboardParams, row: Row, keyboard: Keyboard): Boolean = false

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? {
        if (!params.mId.mShowCommaKey || !isStandardBottomBarMode(params.mId.mMode)) return null
        return commaKey.computeData(params, row, keyboard, coordinate)
    }
}

/**
 * Middle bottom-row slot for the Spacebar (always shown, including URL fields so users can type search queries).
 */
object BottomSpaceOrUrlPeriodKey : AbstractKey {
    override fun countsToKeyCoordinate(params: KeyboardParams, row: Row, keyboard: Keyboard): Boolean =
        TemplateSpaceKey.countsToKeyCoordinate(params, row, keyboard)

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? = TemplateSpaceKey.computeData(params, row, keyboard, coordinate)
}

data class PeriodKey(
    val emailPeriod: AbstractKey = BaseKey(
        ".",
        hint = " ",
        attributes = KeyAttributes(
            width = KeyWidth.Regular,
            style = KeyVisualStyle.Normal,
            moreKeyMode = MoreKeyMode.OnlyExplicit
        )
    ),
    val urlTld: AbstractKey = BaseKey(
        ".com|.com",
        moreKeys = listOf(".", ".org", ".net", ".edu", ".co", ".in"),
        hint = " ",
        attributes = KeyAttributes(
            width = KeyWidth.Regular,
            style = KeyVisualStyle.Normal,
            showPopup = true,
            moreKeyMode = MoreKeyMode.OnlyExplicit,
            labelFlags = LabelFlags(followKeyLabelRatio = true)
        )
    ),
    val latinPeriod: AbstractKey = BaseKey(
        ".",
        moreKeys = listOf("!autoColumnOrder!8", "?", "!", ",", "…", ";", ":", "'", "\"", "(", ")", "/", "-", "@", "#"),
        hint = " ",
        attributes = KeyAttributes(
            width = KeyWidth.Regular,
            style = KeyVisualStyle.Normal,
            showPopup = true,
            moreKeyMode = MoreKeyMode.OnlyExplicit
        )
    ),
    val latinQuickPeriod: AbstractKey = BaseKey(
        ".",
        moreKeys = listOf("!", ",", "?", "…"),
        hint = " ",
        attributes = KeyAttributes(
            width = KeyWidth.Regular,
            style = KeyVisualStyle.Normal,
            showPopup = true,
            fastMoreKeys = true,
            moreKeyMode = MoreKeyMode.OnlyExplicit
        )
    ),
    val indicPeriod: AbstractKey = BaseKey(
        "\u0964",
        moreKeys = listOf("!autoColumnOrder!8", ".", "?", "!", "…", "\u0965", ",", ";", ":", "-", "'", "\""),
        hint = " ",
        attributes = KeyAttributes(
            width = KeyWidth.Regular,
            style = KeyVisualStyle.Normal,
            showPopup = true,
            moreKeyMode = MoreKeyMode.OnlyExplicit
        )
    )
) : AbstractKey {
    override fun countsToKeyCoordinate(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard
    ): Boolean = false

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? = when {
        params.mId.mMode == KeyboardId.MODE_URL -> urlTld.computeData(params, row, keyboard, coordinate)
        params.mId.mMode == KeyboardId.MODE_EMAIL -> emailPeriod.computeData(params, row, keyboard, coordinate)
        isStandardBottomBarMode(params.mId.mMode) && params.mId.mShowPeriodKey -> {
            val lang = params.mId.locale.language
            when {
                lang == "as" || lang == "bn" || lang == "hi" ->
                    indicPeriod.computeData(params, row, keyboard, coordinate)
                params.mId.mAlternativePeriodKey ->
                    latinQuickPeriod.computeData(params, row, keyboard, coordinate)
                else ->
                    latinPeriod.computeData(params, row, keyboard, coordinate)
            }
        }
        else -> null
    }
}

val TemplatePeriodKey = PeriodKey()

/**
 * Left bottom key for iOS 3x4 Number Pad:
 * - Shows ABC to return to letters when opened via the 123 key in text/email/url modes
 * - Shows / for date/time fields
 * - Shows . for number fields
 */
@Serializable
@SerialName("numpad_left")
data class NumberPadLeftKey(
    val attributes: KeyAttributes = KeyAttributes()
) : AbstractKey {
    private fun selectKey(params: KeyboardParams): Key = when (params.mId.mMode) {
        KeyboardId.MODE_DATE,
        KeyboardId.MODE_TIME,
        KeyboardId.MODE_DATETIME -> BaseKey(
            spec = "/",
            moreKeys = listOf(":", "-", "."),
            attributes = attributes + FunctionalAttributes
        )
        KeyboardId.MODE_NUMBER -> BaseKey(
            spec = ".",
            moreKeys = listOf(",", "-"),
            attributes = attributes + FunctionalAttributes
        )
        else -> AlphabetKey(attributes = attributes)
    }

    override fun countsToKeyCoordinate(params: KeyboardParams, row: Row, keyboard: Keyboard): Boolean = false

    override fun computeData(
        params: KeyboardParams,
        row: Row,
        keyboard: Keyboard,
        coordinate: KeyCoordinate
    ): ComputedKeyData? = selectKey(params).computeData(params, row, keyboard, coordinate)
}

val TemplateNumberPadLeftKey = NumberPadLeftKey()

val TemplateKeys = mapOf(
    "shift" to TemplateShiftKey,
    "delete" to TemplateDeleteKey,
    "space" to TemplateSpaceKey,
    "enter" to TemplateEnterKey,
    "symbols" to TemplateSymbolsKey,
    "alphabet" to TemplateAlphabetKey,
    "action" to TemplateActionKey,
    "number" to TemplateNumberKey,
    "contextual" to TemplateContextualKey,
    "zwnj" to TemplateZWNJKey,
    "optionalzwnj" to TemplateOptionalZWNJKey,
    "gap" to TemplateGapKey,
    "alt0" to TemplateAlt0Key,
    "alt1" to TemplateAlt1Key,
    "alt2" to TemplateAlt2Key,
    "period" to TemplatePeriodKey,
    "comma" to TemplateCommaKey,
    "numpad_left" to TemplateNumberPadLeftKey,

    "currency1" to TemplateCurrencyKey("£"),
    "currency2" to TemplateCurrencyKey("¢"),
    "currency3" to TemplateCurrencyKey("€"),
    "currency4" to TemplateCurrencyKey("¥"),
)
