package org.futo.inputmethod.latin.uix.actions

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalResources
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
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.Action
import org.futo.inputmethod.latin.uix.ActionWindow
import org.futo.inputmethod.latin.uix.IOSActionBarIcon
import org.futo.inputmethod.latin.uix.IOSTopBarPillContainer
import org.futo.inputmethod.latin.uix.LocalKeyboardScheme
import org.futo.inputmethod.latin.uix.LocalManager
import org.futo.inputmethod.latin.uix.LocalTopBarPillState
import org.futo.inputmethod.latin.uix.iosTopBarPillWidth
import org.futo.inputmethod.latin.uix.actions.clipboard.ClipboardHistoryAction
import org.futo.inputmethod.latin.uix.getSettingBlocking
import org.futo.inputmethod.latin.uix.isDirectBootUnlocked
import org.futo.inputmethod.latin.uix.settings.ContinuousSquircle
import org.futo.inputmethod.latin.uix.settings.IOSType
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.SettingsActivity
import org.futo.inputmethod.latin.uix.settings.WarningTip
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import org.futo.inputmethod.latin.uix.theme.LocalLiquidGlassBackdrop
import org.futo.inputmethod.latin.uix.theme.Typography
import org.futo.inputmethod.latin.uix.theme.currentLiquidGlassPalette
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState


@Composable
fun ActionItem(
    action: Action,
    modifier: Modifier = Modifier,
    dragIcon: Boolean = false,
    dragIconModifier: Modifier = Modifier,
    useIOSStyle: Boolean = false
) {
    val iosPalette = if (useIOSStyle) iosPalette() else null
    val cardColor = iosPalette?.surfaceContainer ?: LocalKeyboardScheme.current.keyboardContainer
    val contentColor = iosPalette?.onSurface ?: LocalKeyboardScheme.current.onKeyboardContainer
    val cardShape = if (useIOSStyle) ContinuousSquircle(14.dp) else RoundedCornerShape(16.dp)
    val borderModifier = if (iosPalette != null) {
        Modifier.border(0.5.dp, iosPalette.outline, cardShape)
    } else {
        Modifier
    }

    Surface(
        color = cardColor,
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .then(borderModifier),
        shape = cardShape
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {

                if (dragIcon) {
                    Icon(
                        painterResource(id = R.drawable.sf_move),
                        contentDescription = null,
                        modifier = dragIconModifier
                            .size(16.dp)
                            .align(Alignment.TopEnd),
                        tint = (iosPalette?.onSurfaceMuted ?: LocalContentColor.current.copy(alpha = 0.6f))
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Center)
                        .padding(6.dp)
                ) {
                    Spacer(modifier = Modifier.weight(1.0f))
                    Icon(
                        painterResource(id = action.icon),
                        contentDescription = null,
                        modifier = Modifier
                            .size(24.dp)
                            .align(CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.weight(1.0f))

                    Text(
                        stringResource(id = action.name),
                        modifier = Modifier.align(CenterHorizontally),
                        style = if (useIOSStyle) {
                            IOSType.Caption.copy(lineHeight = 13.sp)
                        } else {
                            Typography.Small.copy(lineHeight = 12.sp)
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}


@Composable
@Preview(showBackground = true)
fun MoreActionsView() {
    val manager = if(LocalInspectionMode.current) { null } else { LocalManager.current }
    val context = LocalContext.current

    val actionList = if(LocalInspectionMode.current) {
        ActionsSettings.default
    } else {
        useDataStoreValue(ActionsSettings)
    }

    val passwordManager = if (LocalInspectionMode.current) {
        null
    } else {
        remember(context) { resolvePasswordManagerApp(context) }
    }

    val map = remember(actionList) {
        actionList.toActionEditorItems().ensureWellFormed().toActionMap()
    }

    val actions = remember(map, passwordManager) {
        (map[ActionCategory.More] ?: listOf()).filter {
            it.shownInEditor && (it != PasswordManagerAction || passwordManager != null)
        }
    }

    if(actions.isEmpty()) {
        ScreenTitle(stringResource(R.string.action_editor_warning_no_actions))
    }

    LazyVerticalGrid(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        columns = GridCells.Adaptive(98.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(actions, key = { it.name }) {
            ActionItem(it, Modifier.clickable {
                manager!!.activateAction(it)
            })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ActionsEditor(
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
    useIOSStyle: Boolean = true,
    header: @Composable () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val view = LocalView.current
    val iosPalette = if (useIOSStyle) iosPalette() else null
    val isInspection = LocalInspectionMode.current

    val initialList: List<ActionEditorItem> = if(!isInspection) {
        remember {
            context.getSettingBlocking(ActionsSettings).toActionEditorItems().ensureWellFormed().filter {
                it !is ActionEditorItem.Item || it.action.shownInEditor
            }
        }
    } else {
        DefaultActionSettings.flattenToActionEditorItems().filter {
            it !is ActionEditorItem.Item || it.action.shownInEditor
        }
    }

    val list = remember { initialList.toMutableStateList() }
    val persistActions = {
        if (!isInspection) {
            context.updateSettingsWithNewActions(list.toActionMap())
        }
    }
    val lazyListState = rememberLazyGridState()
    val reorderableLazyListState = rememberReorderableLazyGridState(lazyListState) { from, to ->
        val itemToAdd = list.removeAt(from.index)
        list.add(to.index, itemToAdd)

        view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_FREQUENT_TICK)
    }

    if(!isInspection) {
        DisposableEffect(Unit) {
            onDispose {
                persistActions()
            }
        }
    }

    val actionMap = list.toActionMap()

    LazyVerticalGrid(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        state = lazyListState,
        columns = GridCells.Adaptive(98.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        items(list, key = { it.toKey() }, span = {
            when(it) {
                is ActionEditorItem.Item -> GridItemSpan(1)
                is ActionEditorItem.Separator -> GridItemSpan(maxLineSpan)
            }
        }) {
            when(it) {
                is ActionEditorItem.Item -> {
                    ReorderableItem(reorderableLazyListState, key = it.toKey()) { isDragging ->
                        ActionItem(it.action, Modifier.longPressDraggableHandle(
                            onDragStarted = {
                                view.performHapticFeedback(HapticFeedbackConstants.DRAG_START)
                            },
                            onDragStopped = {
                                view.performHapticFeedback(HapticFeedbackConstants.GESTURE_END)
                                persistActions()
                            },
                        ), dragIcon = true, dragIconModifier = Modifier.draggableHandle(), useIOSStyle = useIOSStyle)
                    }
                }
                is ActionEditorItem.Separator -> {
                    ReorderableItem(reorderableLazyListState, modifier = Modifier.fillMaxWidth(), key = it.toKey(), enabled = it.category != ActionCategory.entries[0]) { _ ->
                        Column {
                            if (it.category == ActionCategory.entries[0]) {
                                header()
                                
                                if (actionMap[ActionCategory.ActionKey]?.let { it.size > 1 } == true) {
                                    WarningTip(stringResource(R.string.action_editor_error_more_than_one_action_key))
                                } else if (actionMap[ActionCategory.PinnedKey]?.let { it.size > 3 } == true) {
                                    WarningTip(stringResource(R.string.action_editor_warning_too_many_pinned))
                                }
                            }
                            Text(
                                text = it.category.name(resources).uppercase(),
                                modifier = Modifier.padding(top = 18.dp, start = 4.dp),
                                style = if (iosPalette != null) IOSType.SectionHeader else Typography.Heading.MediumMl,
                                color = iosPalette?.onSurfaceMuted ?: LocalContentColor.current.copy(alpha = 0.6f)
                            )
                            Text(
                                text = it.category.description(resources),
                                modifier = Modifier.padding(top = 2.dp, start = 4.dp),
                                style = IOSType.Caption,
                                color = (iosPalette?.onSurfaceMuted ?: LocalContentColor.current).copy(alpha = 0.72f)
                            )

                            if(actionMap[it.category]?.isEmpty() == true && it.category != ActionCategory.entries.last()) {
                                TextButton(onClick = {
                                    val selfIdx = list.indexOf(it)
                                    val itemToMove = list.subList(
                                        selfIdx,
                                        list.size
                                    ).firstOrNull { v -> v is ActionEditorItem.Item }

                                    if (itemToMove != null) {
                                        val idx = list.indexOf(itemToMove)

                                        list.add(selfIdx + 1, list.removeAt(idx))
                                        persistActions()
                                    }
                                }) {
                                    Text(
                                        stringResource(R.string.action_editor_add_next_action),
                                        color = iosPalette?.accentBlue ?: LocalContentColor.current
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ActionEditor() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.75f),
        color = LocalKeyboardScheme.current.keyboardSurface,
        contentColor = LocalKeyboardScheme.current.onSurface,
        shape = RoundedCornerShape(32.dp, 32.dp, 0.dp, 0.dp)
    ) {
        ActionsEditor {
            ScreenTitle(title = stringResource(R.string.action_editor_edit_actions))
        }
    }
}


val MoreActionsAction: Action = Action(
    icon = R.drawable.sf_grid,
    name = R.string.action_more_actions_title,
    simplePressImpl = null,
    shownInEditor = false,
    windowImpl = { manager, _ ->
        object : ActionWindow() {
            @Composable
            override fun windowName(): String = stringResource(id = R.string.action_more_actions_title)

            @Composable
            override fun WindowContents(keyboardShown: Boolean) {
                val scheme = LocalKeyboardScheme.current
                if (scheme.isIOSLiquidGlass) {
                    val context = LocalContext.current
                    val actionList = useDataStoreValue(ActionsSettings)
                    val iconPx = with(LocalDensity.current) { 36.dp.toPx().toInt().coerceAtLeast(64) }
                    val passwordManager = remember(context, iconPx) {
                        resolvePasswordManagerApp(context, iconPx)
                    }
                    val moreActions = remember(actionList, passwordManager) {
                        val map = actionList.toActionEditorItems().ensureWellFormed().toActionMap()
                        (map[ActionCategory.More] ?: listOf()).filter {
                            it.shownInEditor && (it != PasswordManagerAction || passwordManager != null)
                        }
                    }
                    IOSGridMenuPanel(
                        actions = moreActions,
                        passwordManager = passwordManager,
                        onActionTap = { action ->
                            if (action == KeyboardModeAction) {
                                manager.showResizer()
                            } else {
                                manager.activateAction(action)
                            }
                        },
                        onActionLongPress = { action ->
                            action.altPressImpl?.invoke(manager, null)
                        }
                    )
                } else {
                    MoreActionsView()
                }
            }

            @Composable
            override fun leftIconCount(): Int = 2

            @Composable
            override fun rightIconCount(pinnedCount: Int): Int = pinnedCount

            @Composable
            override fun WindowLeftAccessory() {
                val scheme = LocalKeyboardScheme.current
                if (!scheme.isIOSLiquidGlass) return
                val palette = currentLiquidGlassPalette(scheme.isDark)
                val pillState = LocalTopBarPillState.current
                val context = LocalContext.current
                Box(
                    modifier = Modifier
                        .then(
                            if (pillState.showBackground) Modifier.size(34.dp)
                            else Modifier.size(40.dp)
                        )
                        .pointerInput(Unit) {
                            detectTapGestures {
                                if (context.isDirectBootUnlocked && !manager.isDeviceLocked()) {
                                    manager.closeActionWindow()
                                    SettingsActivity.openToNavDest(context, "actions")
                                } else {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.action_clipboard_manager_error_device_locked_title),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                    contentAlignment = Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.sf_move),
                        contentDescription = stringResource(R.string.action_editor_title),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(if (pillState.showBackground) 22.dp else 21.dp)
                    )
                }
            }

            @Composable
            override fun WindowTitleBar(rowScope: RowScope) {
                val scheme = LocalKeyboardScheme.current
                if (scheme.isIOSLiquidGlass) {
                    val palette = currentLiquidGlassPalette(scheme.isDark)
                    val pillState = LocalTopBarPillState.current
                    val context = LocalContext.current
                    val pinnedRaw = useDataStoreValue(PinnedActions)
                    val pmIconPx = with(LocalDensity.current) { 24.dp.toPx().toInt().coerceAtLeast(48) }
                    val passwordManager = remember(context, pmIconPx) {
                        resolvePasswordManagerApp(context, pmIconPx)
                    }
                    val pinnedActions = remember(pinnedRaw, passwordManager) {
                        pinnedRaw.toActionList().distinct().filter {
                            it.shownInEditor && (it != PasswordManagerAction || passwordManager != null)
                        }
                    }
                    val triggerPinnedTap: (Action) -> Unit = { action ->
                        if (action == KeyboardModeAction) {
                            manager.showResizer()
                        } else {
                            manager.activateAction(action)
                        }
                    }
                    with(rowScope) {
                        Spacer(modifier = Modifier.weight(1.0f))
                        if (pillState.showBackground) {
                            val count = pinnedActions.size
                            if (count > 0) {
                                val lastAction = pinnedActions.last()
                                val lastPmIcon = if (lastAction == PasswordManagerAction) passwordManager?.iconBitmap else null
                                SideEffect {
                                    pillState.rightPill.anchorSnapshot =
                                        org.futo.inputmethod.latin.uix.TopBarPillIconSnapshot.ActionIcon(lastAction, lastPmIcon)
                                }
                                val rightW = pillState.rightPill.displayWidth(count)
                                val rightScale = pillState.rightPill.displayScale(count)
                                IOSTopBarPillContainer(width = rightW, palette = palette, alignEnd = true, scale = rightScale) {
                                    pinnedActions.forEachIndexed { index, action ->
                                        val distFromAnchor = (count - 1) - index
                                        IOSActionBarIcon(
                                            action = action,
                                            palette = palette,
                                            passwordManagerAppIcon = if (action == PasswordManagerAction) passwordManager?.iconBitmap else null,
                                            pillMode = true,
                                            slotAlpha = pillState.rightPill.slotAlpha(distFromAnchor, count),
                                            onTap = { triggerPinnedTap(action) },
                                            onLongPress = action.altPressImpl?.let { alt -> { alt(manager, null) } }
                                        )
                                    }
                                }
                            } else if (pillState.rightPill.shouldRenderGhost(0)) {
                                org.futo.inputmethod.latin.uix.IOSClosingGhostPill(
                                    controller = pillState.rightPill,
                                    palette = palette,
                                    alignEnd = true
                                )
                            }
                        } else if (pinnedActions.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxHeight(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                pinnedActions.forEach { action ->
                                    IOSActionBarIcon(
                                        action = action,
                                        palette = palette,
                                        passwordManagerAppIcon = if (action == PasswordManagerAction) passwordManager?.iconBitmap else null,
                                        pillMode = false,
                                        onTap = { triggerPinnedTap(action) },
                                        onLongPress = action.altPressImpl?.let { alt -> { alt(manager, null) } }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    super.WindowTitleBar(rowScope)

                    OutlinedButton(onClick = { manager.showActionEditor() }, modifier = Modifier.padding(8.dp, 0.dp)) {
                        Text(stringResource(R.string.action_editor_edit_actions), color = LocalKeyboardScheme.current.onSurface)
                    }
                }
            }
        }
    },
)

private data class IOSMenuEntry(
    val id: String,
    val iconRes: Int? = null,
    val appIcon: ImageBitmap? = null,
    val label: String,
    val onClick: () -> Unit,
    val onLongClick: (() -> Unit)? = null
)

@Composable
private fun IOSGridMenuPanel(
    actions: List<Action>,
    passwordManager: PasswordManagerAppInfo?,
    onActionTap: (Action) -> Unit,
    onActionLongPress: (Action) -> Unit
) {
    val scheme = LocalKeyboardScheme.current
    val backdrop = LocalLiquidGlassBackdrop.current
    val palette = currentLiquidGlassPalette(scheme.isDark)
    val items = actions.map { action ->
        if (action == PasswordManagerAction && passwordManager != null) {
            IOSMenuEntry(
                id = "pm_${passwordManager.packageName}",
                appIcon = passwordManager.iconBitmap,
                label = passwordManager.label,
                onClick = { onActionTap(action) },
                onLongClick = null
            )
        } else {
            IOSMenuEntry(
                id = ActionRegistry.actionToStringId(action),
                iconRes = action.icon,
                label = stringResource(action.name),
                onClick = { onActionTap(action) },
                onLongClick = action.altPressImpl?.let { { onActionLongPress(action) } }
            )
        }
    }

    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Center) {
            Text(
                text = stringResource(R.string.action_editor_warning_no_actions),
                style = Typography.Body.Medium,
                color = palette.textSecondary
            )
        }
        return
    }

    LazyVerticalGrid(
        modifier = Modifier.fillMaxSize(),
        columns = GridCells.Fixed(4),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(items, key = { it.id }) { entry ->
            IOSMenuTile(
                iconRes = entry.iconRes,
                appIcon = entry.appIcon,
                label = entry.label,
                palette = palette,
                isDark = scheme.isDark,
                backdrop = backdrop,
                onClick = entry.onClick,
                onLongClick = entry.onLongClick
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IOSMenuTile(
    iconRes: Int? = null,
    appIcon: ImageBitmap? = null,
    label: String,
    palette: org.futo.inputmethod.latin.uix.theme.LiquidGlassPalette,
    isDark: Boolean,
    backdrop: com.kyant.backdrop.backdrops.LayerBackdrop?,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val shape = RoundedRectangle(9.dp, RoundedCornerStyle.Continuous)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 2.dp),
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(shape)
                .background(palette.keyCap, shape),
            contentAlignment = Center
        ) {
            when {
                appIcon != null -> Image(
                    bitmap = appIcon,
                    contentDescription = label,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedRectangle(8.dp, RoundedCornerStyle.Continuous))
                )
                iconRes != null -> Icon(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    tint = palette.textPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Text(
            text = label,
            style = Typography.Small.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                color = palette.textPrimary
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
