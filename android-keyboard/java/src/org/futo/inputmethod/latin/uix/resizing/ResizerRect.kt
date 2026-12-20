package org.futo.inputmethod.latin.uix.resizing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import org.futo.inputmethod.latin.R
import kotlin.math.roundToInt


enum class CurrentDraggingTarget {
    Left,
    Right,
    Top,
    Bottom,
    Center
}

private fun CurrentDraggingTarget.computeOffset(size: Size): Offset = when(this) {
    CurrentDraggingTarget.Top -> Offset(size.width * 0.5f, 0.0f)
    CurrentDraggingTarget.Bottom -> Offset(size.width * 0.5f, size.height)
    CurrentDraggingTarget.Left -> Offset(0.0f, size.height * 0.5f)
    CurrentDraggingTarget.Right -> Offset(size.width, size.height * 0.5f)
    CurrentDraggingTarget.Center -> Offset(size.width * 0.5f, size.height * 0.5f)
}

private fun CurrentDraggingTarget.computePreviewOffset(size: IntSize, inset: DragDelta): Offset {
    val left = inset.left
    val top = inset.top
    val right = size.width + inset.right
    val bottom = size.height + inset.bottom
    return when (this) {
        CurrentDraggingTarget.Top -> Offset((left + right) * 0.5f, top)
        CurrentDraggingTarget.Bottom -> Offset((left + right) * 0.5f, bottom)
        CurrentDraggingTarget.Left -> Offset(left, (top + bottom) * 0.5f)
        CurrentDraggingTarget.Right -> Offset(right, (top + bottom) * 0.5f)
        CurrentDraggingTarget.Center -> Offset((left + right) * 0.5f, (top + bottom) * 0.5f)
    }
}

private fun CurrentDraggingTarget.dragDelta(offset: Offset): DragDelta = when(this) {
    CurrentDraggingTarget.Top -> DragDelta(top = offset.y)
    CurrentDraggingTarget.Bottom -> DragDelta(bottom = offset.y)
    CurrentDraggingTarget.Left -> DragDelta(left = offset.x)
    CurrentDraggingTarget.Right -> DragDelta(right = offset.x)
    CurrentDraggingTarget.Center -> DragDelta(
        left   = offset.x,
        right  = offset.x,
        top    = offset.y,
        bottom = offset.y
    )
}

data class DragDelta(
    val left: Float = 0.0f,
    val top: Float = 0.0f,
    val right: Float = 0.0f,
    val bottom: Float = 0.0f
)


@Composable
fun BoxScope.ResizerRect(
    previewInset: DragDelta,
    onDragged: (DragDelta) -> Boolean,
    onDragEnd: () -> Unit,
    showResetApply: Boolean,
    onApply: () -> Unit,
    onReset: () -> Unit,
    shape: RoundedCornerShape = RoundedCornerShape(4.dp)
) {
    val draggingState = remember { mutableStateOf<CurrentDraggingTarget?>(null) }
    val wasAccepted = remember { mutableStateOf(true) }
    val currentPreviewInset by rememberUpdatedState(previewInset)
    val currentOnDragged by rememberUpdatedState(onDragged)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    Box(
        Modifier
            .matchParentSize()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        draggingState.value = CurrentDraggingTarget.entries.minBy {
                            offset.minus(it.computePreviewOffset(size, currentPreviewInset)).getDistanceSquared()
                        }
                    },
                    onDrag = { _, amount ->
                        draggingState.value?.let {
                            wasAccepted.value = currentOnDragged(it.dragDelta(amount))
                        }
                    },
                    onDragEnd = {
                        draggingState.value = null
                        wasAccepted.value = true
                        currentOnDragEnd()
                    },
                    onDragCancel = {
                        draggingState.value = null
                        wasAccepted.value = true
                        currentOnDragEnd()
                    }
                )
            }
    ) {
        Box(
            Modifier
                .layout { measurable, constraints ->
                    val baseW = constraints.maxWidth
                    val baseH = constraints.maxHeight
                    val leftPx = previewInset.left.roundToInt()
                    val topPx = previewInset.top.roundToInt()
                    val rightPx = previewInset.right.roundToInt()
                    val bottomPx = previewInset.bottom.roundToInt()
                    val w = (baseW + rightPx - leftPx).coerceAtLeast(1)
                    val h = (baseH + bottomPx - topPx).coerceAtLeast(1)
                    val placeable = measurable.measure(Constraints.fixed(w, h))
                    layout(baseW, baseH) {
                        placeable.place(leftPx, topPx)
                    }
                }
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.5f), shape)
                .border(
                    3.dp, if (!wasAccepted.value) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }, shape
                )
                .clip(shape)
        ) {
            val primaryColor = MaterialTheme.colorScheme.primary
            val primaryInverseColor = MaterialTheme.colorScheme.inversePrimary
            val errorColor = MaterialTheme.colorScheme.error
            val radius = with(LocalDensity.current) { 24.dp.toPx() }

            Canvas(Modifier.matchParentSize(), onDraw = {
                CurrentDraggingTarget.entries.forEach {
                    drawCircle(
                        color = if (!wasAccepted.value) {
                            errorColor
                        } else if (draggingState.value == it) {
                            primaryInverseColor
                        } else {
                            primaryColor
                        },
                        radius = radius,
                        center = it.computeOffset(size)
                    )
                }
            })

            if (showResetApply) {
                Row(
                    Modifier
                        .align(Alignment.Center)
                        .absoluteOffset(y = 48.dp)
                ) {
                    TextButton({ onReset() }) { Text(stringResource(R.string.action_keyboard_modes_resizing_reset_size)) }
                    Spacer(Modifier.width(16.dp))
                    TextButton({ onApply() }) { Text(stringResource(R.string.action_keyboard_modes_resizing_apply_new_size)) }
                }
            }
        }
    }
}
