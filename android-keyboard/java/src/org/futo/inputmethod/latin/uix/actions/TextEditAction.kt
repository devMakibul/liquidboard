package org.futo.inputmethod.latin.uix.actions

import android.view.KeyEvent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.shapes.RoundedCornerStyle
import com.kyant.shapes.RoundedRectangle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.common.Constants
import org.futo.inputmethod.latin.uix.Action
import org.futo.inputmethod.latin.uix.ActionWindow
import org.futo.inputmethod.latin.uix.LocalKeyboardScheme
import org.futo.inputmethod.latin.uix.theme.LiquidGlassTokens
import org.futo.inputmethod.latin.uix.theme.currentLiquidGlassPalette
import org.futo.inputmethod.latin.uix.theme.Typography

@Composable
fun IconWithColor(@DrawableRes iconId: Int, iconColor: Color, modifier: Modifier = Modifier) {
    val icon = painterResource(id = iconId)

    Canvas(modifier = modifier) {
        translate(
            left = this.size.width / 2.0f - icon.intrinsicSize.width / 2.0f,
            top = this.size.height / 2.0f - icon.intrinsicSize.height / 2.0f
        ) {
            with(icon) {
                draw(
                    icon.intrinsicSize,
                    colorFilter = ColorFilter.tint(
                        iconColor
                    )
                )
            }
        }
    }
}

@Composable
fun TogglableKey(
    onToggle: (Boolean) -> Unit,
    toggled: Boolean,
    modifier: Modifier = Modifier,
    contents: @Composable (color: Color) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(isPressed) {
        if(isPressed) {
            onToggle(!toggled)
        }
    }

    Surface(
        modifier = modifier
            .padding(4.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = { }
            ),
        shape = RoundedCornerShape(8.dp),
        color = if(toggled) { MaterialTheme.colorScheme.secondary } else { MaterialTheme.colorScheme.secondaryContainer }
    ) {
        contents(if(toggled) { MaterialTheme.colorScheme.onSecondary } else { MaterialTheme.colorScheme.onSecondaryContainer })
    }

}

@Composable
fun Modifier.repeatablyClickableAction(repeatable: Boolean = true, onTrigger: (Boolean) -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val currentOnTrigger by rememberUpdatedState(onTrigger)

    LaunchedEffect(interactionSource, repeatable) {
        var repeatJob: Job? = null

        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    currentOnTrigger(false)

                    if (repeatable) {
                        repeatJob?.cancel()
                        repeatJob = launch {
                            delay(420L)
                            while (isActive) {
                                currentOnTrigger(true)
                                delay(48L)
                            }
                        }
                    }
                }
                is PressInteraction.Release,
                is PressInteraction.Cancel -> {
                    repeatJob?.cancel()
                    repeatJob = null
                }
            }
        }
    }

    return this.clickable(
        interactionSource = interactionSource,
        indication = LocalIndication.current,
        onClick = { }
    )
}

@Composable
fun ActionKey(
    onTrigger: () -> Unit,
    modifier: Modifier = Modifier,
    repeatable: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
    contents: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .padding(4.dp)
            .repeatablyClickableAction(
                repeatable = repeatable,
                onTrigger = { onTrigger() }
            ),
        shape = RoundedCornerShape(8.dp),
        color = color
    ) {
        contents()
    }
}

@Composable
fun ArrowKeys(
    modifier: Modifier,
    moveCursor: (direction: Direction) -> Unit
) {
    Row(modifier = modifier) {
        ActionKey(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxHeight(),
            onTrigger = { moveCursor(Direction.Left) }
        ) {
            IconWithColor(
                iconId = R.drawable.arrow_left,
                iconColor = MaterialTheme.colorScheme.onPrimary
            )
        }

        Column(modifier = Modifier
            .weight(1.0f)
            .fillMaxHeight()) {
            ActionKey(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxWidth(),
                onTrigger = { moveCursor(Direction.Up) }
            ) {
                IconWithColor(
                    iconId = R.drawable.arrow_up,
                    iconColor = MaterialTheme.colorScheme.onPrimary
                )
            }


            ActionKey(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxWidth(),
                onTrigger = { moveCursor(Direction.Down) }
            ) {
                IconWithColor(
                    iconId = R.drawable.arrow_down,
                    iconColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        ActionKey(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxHeight(),
            onTrigger = { moveCursor(Direction.Right) }
        ) {
            IconWithColor(
                iconId = R.drawable.arrow_right,
                iconColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun CtrlShiftMetaKeys(modifier: Modifier, ctrlState: MutableState<Boolean>, shiftState: MutableState<Boolean>) {
    Row(modifier = modifier) {
        TogglableKey(
            onToggle = { ctrlState.value = it },
            toggled = ctrlState.value,
            modifier = Modifier
                .weight(1.0f)
                .fillMaxHeight()
        ) {
            IconWithColor(
                iconId = R.drawable.ctrl,
                iconColor = it
            )
        }
        TogglableKey(
            onToggle = { shiftState.value = it },
            toggled = shiftState.value,
            modifier = Modifier
                .weight(1.0f)
                .fillMaxHeight()
        ) {
            IconWithColor(
                iconId = R.drawable.shift,
                iconColor = it
            )
        }
    }
}

@Composable
fun SideKeys(modifier: Modifier, onEvent: (Int, Int) -> Unit, onCodePoint: (Int) -> Unit, keyboardShown: Boolean) {
    Column(modifier = modifier) {
        ActionKey(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth(),
            repeatable = false,
            color = MaterialTheme.colorScheme.primaryContainer,
            onTrigger = { onEvent(KeyEvent.KEYCODE_C, KeyEvent.META_CTRL_ON) }
        ) {
            IconWithColor(
                iconId = R.drawable.copy,
                iconColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        ActionKey(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth(),
            repeatable = false,
            color = MaterialTheme.colorScheme.primaryContainer,
            onTrigger = { onEvent(KeyEvent.KEYCODE_V, KeyEvent.META_CTRL_ON) }
        ) {
            IconWithColor(
                iconId = R.drawable.clipboard,
                iconColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        if(!keyboardShown) {
            ActionKey(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxWidth(),
                repeatable = true,
                color = MaterialTheme.colorScheme.primaryContainer,
                onTrigger = { onCodePoint(Constants.CODE_DELETE) }
            ) {
                IconWithColor(
                    iconId = R.drawable.delete,
                    iconColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }


        Row(modifier = Modifier
            .weight(1.0f)
            .fillMaxWidth()) {
            ActionKey(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxHeight(),
                repeatable = false,
                color = MaterialTheme.colorScheme.primaryContainer,
                onTrigger = { onEvent(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON) }
            ) {
                IconWithColor(
                    iconId = R.drawable.undo,
                    iconColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            ActionKey(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxHeight(),
                repeatable = false,
                color = MaterialTheme.colorScheme.primaryContainer,
                onTrigger = { onEvent(KeyEvent.KEYCODE_Y, KeyEvent.META_CTRL_ON) }
            ) {
                IconWithColor(
                    iconId = R.drawable.redo,
                    iconColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

enum class Direction {
    Left,
    Right,
    Up,
    Down
}

@Composable
fun TextEditScreen(
    onCodePoint: (Int) -> Unit,
    onEvent: (Int, Int) -> Unit,
    moveCursor: (direction: Direction, ctrl: Boolean, shift: Boolean) -> Unit,
    keyboardShown: Boolean
) {
    val shiftState = remember { mutableStateOf(false) }
    val ctrlState = remember { mutableStateOf(false) }

    val sendMoveCursor = { direction: Direction -> moveCursor(direction, ctrlState.value, shiftState.value) }

    Row(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier
            .fillMaxHeight()
            .weight(3.0f)) {
            ArrowKeys(
                modifier = Modifier
                    .weight(3.0f)
                    .fillMaxWidth(),
                moveCursor = sendMoveCursor
            )
            CtrlShiftMetaKeys(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxWidth(),
                ctrlState = ctrlState,
                shiftState = shiftState
            )
        }
        SideKeys(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1.0f),
            onEvent = onEvent,
            onCodePoint = onCodePoint,
            keyboardShown = keyboardShown
        )
    }
}

val TextEditAction = Action(
    icon = R.drawable.sf_text_edit,
    name = R.string.action_text_editor_title,
    simplePressImpl = null,
    persistentState = null,
    canShowKeyboard = false,
    windowImpl = { manager, persistentState ->
        object : ActionWindow() {
            @Composable
            override fun windowName(): String {
                return stringResource(R.string.action_text_editor_title)
            }

            @Composable
            override fun WindowContents(keyboardShown: Boolean) {
                val view = LocalView.current
                val scheme = LocalKeyboardScheme.current
                if (scheme.isIOSLiquidGlass) {
                    val hasSelection by manager.hasSelection()
                    IOSTextEditScreen(
                        hasSelection = hasSelection,
                        onMoveCursor = { direction, select ->
                            when (direction) {
                                Direction.Left -> manager.cursorLeft(1, stepOverWords = false, select = select)
                                Direction.Right -> manager.cursorRight(1, stepOverWords = false, select = select)
                                Direction.Up -> manager.sendKeyEvent(
                                    KeyEvent.KEYCODE_DPAD_UP,
                                    if (select) KeyEvent.META_SHIFT_ON else 0
                                )
                                Direction.Down -> manager.sendKeyEvent(
                                    KeyEvent.KEYCODE_DPAD_DOWN,
                                    if (select) KeyEvent.META_SHIFT_ON else 0
                                )
                            }
                            manager.performHapticAndAudioFeedback(Constants.CODE_TAB, view)
                        },
                        onMoveEdge = { end, select ->
                            manager.moveCursorToLineEdge(end = end, select = select)
                            manager.performHapticAndAudioFeedback(Constants.CODE_TAB, view)
                        },
                        onSelectAllOrCut = {
                            if (hasSelection) {
                                if (!manager.performContextMenuAction(android.R.id.cut)) {
                                    manager.copyToClipboard(cut = true)
                                }
                            } else {
                                manager.performContextMenuAction(android.R.id.selectAll)
                            }
                            manager.performHapticAndAudioFeedback(Constants.CODE_TAB, view)
                        },
                        onCopy = {
                            if (!manager.performContextMenuAction(android.R.id.copy)) {
                                manager.copyToClipboard(cut = false)
                            }
                            manager.performHapticAndAudioFeedback(Constants.CODE_TAB, view)
                        },
                        onPaste = {
                            if (!manager.performContextMenuAction(android.R.id.paste)) {
                                manager.pasteFromClipboard()
                            }
                            manager.performHapticAndAudioFeedback(Constants.CODE_TAB, view)
                        },
                        onBackspace = {
                            manager.sendCodePointEvent(Constants.CODE_DELETE)
                            manager.performHapticAndAudioFeedback(Constants.CODE_DELETE, view)
                        }
                    )
                    return
                }

                TextEditScreen(
                    onCodePoint = { a ->
                        manager.sendCodePointEvent(a)
                        manager.performHapticAndAudioFeedback(a, view)
                    },
                    onEvent = { a, b ->
                        manager.sendKeyEvent(a, b)
                        manager.performHapticAndAudioFeedback(Constants.CODE_TAB, view)
                    },
                    moveCursor = { direction, ctrl, shift ->
                        val keyEventMetaState = 0 or
                                (if(shift) { KeyEvent.META_SHIFT_ON } else { 0 }) or
                                (if(ctrl) { KeyEvent.META_CTRL_ON } else { 0 })

                         when {
                            keyEventMetaState == 0 && direction == Direction.Left ->
                                manager.activateAction(ArrowLeftAction)
                            keyEventMetaState == 0 && direction == Direction.Right ->
                                manager.activateAction(ArrowRightAction)
                            keyEventMetaState == 0 && direction == Direction.Up ->
                                manager.activateAction(ArrowUpAction)
                            keyEventMetaState == 0 && direction == Direction.Down ->
                                manager.activateAction(ArrowDownAction)

                            direction == Direction.Left -> manager.cursorLeft(1, stepOverWords = ctrl, select = shift)
                            direction == Direction.Right -> manager.cursorRight(1, stepOverWords = ctrl, select = shift)
                            direction == Direction.Up -> manager.sendKeyEvent(KeyEvent.KEYCODE_DPAD_UP, keyEventMetaState)
                            direction == Direction.Down -> manager.sendKeyEvent(KeyEvent.KEYCODE_DPAD_DOWN, keyEventMetaState)
                        }

                        manager.performHapticAndAudioFeedback(Constants.CODE_TAB, view)
                    },
                    keyboardShown = keyboardShown
                )
            }
        }
    }
)

@Composable
private fun IOSTextEditTile(
    modifier: Modifier,
    repeatable: Boolean = false,
    isAccentActive: Boolean = false,
    isSecondary: Boolean = false,
    onTrigger: () -> Unit,
    content: @Composable (Color) -> Unit
) {
    val scheme = LocalKeyboardScheme.current
    val palette = currentLiquidGlassPalette(scheme.isDark)
    val shape = RoundedRectangle(9.dp, RoundedCornerStyle.Continuous)

    val tint = when {
        isAccentActive -> palette.accent
        isSecondary -> palette.keyCapSpecial
        else -> palette.keyCap
    }
    val fg = if (isAccentActive) Color.White else palette.textPrimary

    Box(
        modifier = modifier
            .clip(shape)
            .background(tint, shape)
            .repeatablyClickableAction(repeatable = repeatable, onTrigger = { onTrigger() })
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        content(fg)
    }
}

@Composable
private fun IOSTextEditScreen(
    hasSelection: Boolean,
    onMoveCursor: (Direction, Boolean) -> Unit,
    onMoveEdge: (Boolean, Boolean) -> Unit,
    onSelectAllOrCut: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onBackspace: () -> Unit
) {
    val selectActive = remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        val compact = maxHeight < 185.dp
        val gap = if (compact) 5.dp else 7.dp
        val topPad = if (compact) 3.dp else 4.dp
        val bottomPad = if (compact) 6.dp else 2.dp
        val bodyFontSize = if (compact) 12.5.sp else 14.sp
        val actionIconSize = if (compact) 18.dp else 20.dp
        val backspaceIconSize = if (compact) 23.dp else 26.dp

        val availableW = (maxWidth - 16.dp).coerceAtLeast(120.dp)
        val availableH = (maxHeight - topPad - bottomPad).coerceAtLeast(60.dp)
        // Strict table geometry: 4 equal columns (x), 4 equal row units (y),
        // Left/Right chevrons span z = 3y + 2*gap, Home/End span k = (3x + gap) / 2 each.
        val y = ((availableH - gap * 3f) / 4f).coerceAtLeast(12.dp)
        val z = y * 3f + gap * 2f
        val x = ((availableW - gap * 3f) / 4f).coerceAtLeast(24.dp)
        val k = ((x * 3f + gap) / 2f).coerceAtLeast(36.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 8.dp, end = 8.dp, top = topPad, bottom = bottomPad),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            // Top section (height = z = 3y + 2*gap): 4 columns of width x
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(z),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                // Col 1: Chevron Left (width x, height z)
                IOSTextEditTile(
                    modifier = Modifier
                        .width(x)
                        .height(z),
                    repeatable = true,
                    onTrigger = { onMoveCursor(Direction.Left, selectActive.value) }
                ) { fg ->
                    Icon(
                        painter = painterResource(R.drawable.sf_chevron_left),
                        contentDescription = stringResource(R.string.action_cursor_left_title),
                        tint = fg,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Col 2: Chevron Up (y) / Select (y) / Chevron Down (y)
                Column(
                    modifier = Modifier
                        .width(x)
                        .height(z),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    IOSTextEditTile(
                        modifier = Modifier
                            .width(x)
                            .height(y),
                        repeatable = true,
                        onTrigger = { onMoveCursor(Direction.Up, selectActive.value) }
                    ) { fg ->
                        Icon(
                            painter = painterResource(R.drawable.sf_chevron_up),
                            contentDescription = stringResource(R.string.action_cursor_up_title),
                            tint = fg,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IOSTextEditTile(
                        modifier = Modifier
                            .width(x)
                            .height(y),
                        repeatable = false,
                        isAccentActive = selectActive.value,
                        onTrigger = { selectActive.value = !selectActive.value }
                    ) { fg ->
                        Text(
                            text = "Select",
                            style = Typography.Body.Medium.copy(
                                fontSize = bodyFontSize,
                                fontWeight = if (selectActive.value) FontWeight.SemiBold else FontWeight.Medium,
                                color = fg
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IOSTextEditTile(
                        modifier = Modifier
                            .width(x)
                            .height(y),
                        repeatable = true,
                        onTrigger = { onMoveCursor(Direction.Down, selectActive.value) }
                    ) { fg ->
                        Icon(
                            painter = painterResource(R.drawable.sf_chevron_down),
                            contentDescription = stringResource(R.string.action_cursor_down_title),
                            tint = fg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Col 3: Chevron Right (width x, height z)
                IOSTextEditTile(
                    modifier = Modifier
                        .width(x)
                        .height(z),
                    repeatable = true,
                    onTrigger = { onMoveCursor(Direction.Right, selectActive.value) }
                ) { fg ->
                    Icon(
                        painter = painterResource(R.drawable.sf_chevron_right),
                        contentDescription = stringResource(R.string.action_cursor_right_title),
                        tint = fg,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Col 4: Select all/Cut (y) / Copy (y) / Paste (y)
                Column(
                    modifier = Modifier
                        .width(x)
                        .height(z),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    IOSTextEditTile(
                        modifier = Modifier
                            .width(x)
                            .height(y),
                        repeatable = false,
                        isSecondary = true,
                        onTrigger = onSelectAllOrCut
                    ) { fg ->
                        if (hasSelection) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.sf_scissors),
                                    contentDescription = "Cut",
                                    tint = fg,
                                    modifier = Modifier.size(actionIconSize)
                                )
                                Text(
                                    text = "Cut",
                                    style = Typography.SmallMl.copy(
                                        fontSize = bodyFontSize,
                                        color = fg,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        } else {
                            Text(
                                text = "Select all",
                                style = Typography.SmallMl.copy(
                                    fontSize = bodyFontSize,
                                    color = fg,
                                    fontWeight = FontWeight.Medium
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IOSTextEditTile(
                        modifier = Modifier
                            .width(x)
                            .height(y),
                        repeatable = false,
                        isSecondary = true,
                        onTrigger = onCopy
                    ) { fg ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.sf_copy),
                                contentDescription = "Copy",
                                tint = fg,
                                modifier = Modifier.size(actionIconSize)
                            )
                            Text(
                                text = "Copy",
                                style = Typography.SmallMl.copy(
                                    fontSize = bodyFontSize,
                                    color = fg,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    IOSTextEditTile(
                        modifier = Modifier
                            .width(x)
                            .height(y),
                        repeatable = false,
                        isSecondary = true,
                        onTrigger = onPaste
                    ) { fg ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.sf_paste),
                                contentDescription = "Paste",
                                tint = fg,
                                modifier = Modifier.size(actionIconSize)
                            )
                            Text(
                                text = "Paste",
                                style = Typography.SmallMl.copy(
                                    fontSize = bodyFontSize,
                                    color = fg,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Bottom row (height = y): Home (k) | End (k) | Backspace (x)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(y),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                IOSTextEditTile(
                    modifier = Modifier
                        .width(k)
                        .height(y),
                    repeatable = false,
                    isSecondary = true,
                    onTrigger = { onMoveEdge(false, selectActive.value) }
                ) { fg ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.sf_home_line),
                            contentDescription = "Home",
                            tint = fg,
                            modifier = Modifier.size(actionIconSize)
                        )
                        Text(
                            text = "Home",
                            style = Typography.SmallMl.copy(
                                fontSize = bodyFontSize,
                                color = fg,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                IOSTextEditTile(
                    modifier = Modifier
                        .width(k)
                        .height(y),
                    repeatable = false,
                    isSecondary = true,
                    onTrigger = { onMoveEdge(true, selectActive.value) }
                ) { fg ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "End",
                            style = Typography.SmallMl.copy(
                                fontSize = bodyFontSize,
                                color = fg,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            painter = painterResource(R.drawable.sf_end_line),
                            contentDescription = "End",
                            tint = fg,
                            modifier = Modifier.size(actionIconSize)
                        )
                    }
                }

                IOSTextEditTile(
                    modifier = Modifier
                        .width(x)
                        .height(y),
                    repeatable = true,
                    isSecondary = true,
                    onTrigger = onBackspace
                ) { fg ->
                    Icon(
                        painter = painterResource(R.drawable.sf_delete_left),
                        contentDescription = "Backspace",
                        tint = fg,
                        modifier = Modifier.size(backspaceIconSize)
                    )
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun TextEditScreenPreview() {
    Surface(modifier = Modifier.height(256.dp)) {
        TextEditScreen(onCodePoint = { }, onEvent = { _, _ -> }, moveCursor = { _, _, _ -> }, keyboardShown = false)
    }
}
@Composable
@Preview(showBackground = true)
fun TextEditScreenPreviewWithKb() {
    Surface(modifier = Modifier.height(256.dp)) {
        TextEditScreen(onCodePoint = { }, onEvent = { _, _ -> }, moveCursor = { _, _, _ -> }, keyboardShown = true)
    }
}