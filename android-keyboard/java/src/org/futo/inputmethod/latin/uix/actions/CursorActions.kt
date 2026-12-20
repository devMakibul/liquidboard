package org.futo.inputmethod.latin.uix.actions

import android.view.KeyEvent
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.Action
import org.futo.inputmethod.latin.uix.KeyboardManagerForAction

/*
private fun getMetaState(manager: KeyboardManagerForAction): Int =
    if(manager.isShifted()) {
        KeyEvent.META_SHIFT_ON
    } else {
        0
    }
*/

// Disabled due to confusion and inconsistent app behavior
private fun getMetaState(manager: KeyboardManagerForAction): Int = 0


val ArrowUpAction = Action(
    icon = R.drawable.chevron_up,
    name = R.string.action_cursor_up_title,
    simplePressImpl = { manager, _ ->
        manager.sendKeyEvent(KeyEvent.KEYCODE_DPAD_UP, getMetaState(manager))
    },
    windowImpl = null,
    shownInEditor = false,
)

val ArrowDownAction = Action(
    icon = R.drawable.chevron_down,
    name = R.string.action_cursor_down_title,
    simplePressImpl = { manager, _ ->
        manager.sendKeyEvent(KeyEvent.KEYCODE_DPAD_DOWN, getMetaState(manager))
    },
    windowImpl = null,
    shownInEditor = false,
)

val ArrowLeftAction = Action(
    icon = R.drawable.chevron_left,
    name = R.string.action_cursor_left_title,
    simplePressImpl = { manager, _ ->
        manager.cursorLeft(1, stepOverWords = false, select = false)
    },
    windowImpl = null,
    shownInEditor = false,
)

val ArrowRightAction = Action(
    icon = R.drawable.chevron_right,
    name = R.string.action_cursor_right_title,
    simplePressImpl = { manager, _ ->
        manager.cursorRight(1, stepOverWords = false, select = false)
    },
    windowImpl = null,
    shownInEditor = false,
)
