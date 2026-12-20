package org.futo.inputmethod.latin.uix

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.icu.text.BreakIterator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.CursorAnchorInfo
import android.view.inputmethod.InputConnection
import android.widget.PopupWindow
import java.text.Bidi
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import org.futo.inputmethod.latin.InputConnectionUtil
import org.futo.inputmethod.latin.LatinIME
import org.futo.inputmethod.latin.settings.Settings

data class TrackpadAnchorSnapshot(
    val selectionStart: Int,
    val selectionEnd: Int,
    val insertionX: Float,
    val insertionTop: Float,
    val insertionBottom: Float,
    val cursorHeightPx: Float,
    val hasVisibleInsertion: Boolean,
    val editorBoundsScreen: RectF?,
    val visibleLinesScreen: List<RectF>,
    val textSizePx: Float?,
    val fontFamilyName: String?,
    val textStyle: Int,
    val letterSpacing: Float,
    val textScaleX: Float,
    val timestampMs: Long
)

private class TrackpadCursorView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private val screenLoc = IntArray(2)

    private var pointerX = 0f
    private var pointerY = 0f
    private var cursorHeightPx = 26f * density
    private var overlayAlpha = 0f

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0A84FF")
        style = Paint.Style.FILL
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 1.4f * density
    }

    fun setState(x: Float, y: Float, heightPx: Float, alpha: Float) {
        pointerX = x
        pointerY = y
        cursorHeightPx = heightPx.coerceIn(22f * density, 40f * density)
        overlayAlpha = alpha.coerceIn(0f, 1f)
        invalidate()
    }

    fun updatePosition(x: Float, y: Float) {
        pointerX = x
        pointerY = y
        invalidate()
    }

    fun setOverlayAlpha(alpha: Float) {
        overlayAlpha = alpha.coerceIn(0f, 1f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (overlayAlpha <= 0.01f) return

        getLocationOnScreen(screenLoc)
        val cx = pointerX - screenLoc[0]
        val cy = pointerY - screenLoc[1]

        val aInt = (overlayAlpha * 255f).roundToInt().coerceIn(0, 255)
        val halfH = cursorHeightPx * 0.5f
        val barHalfW = 1.7f * density
        val radius = barHalfW

        barPaint.alpha = aInt
        strokePaint.alpha = (overlayAlpha * 245f).roundToInt().coerceIn(0, 255)

        // Vertical rounded cursor line with crisp white stroke
        canvas.drawRoundRect(
            cx - barHalfW,
            cy - halfH,
            cx + barHalfW,
            cy + halfH,
            radius,
            radius,
            barPaint
        )
        canvas.drawRoundRect(
            cx - barHalfW,
            cy - halfH,
            cx + barHalfW,
            cy + halfH,
            radius,
            radius,
            strokePaint
        )
    }
}

class TrackpadCursorController(private val latinIME: LatinIME) {
    private data class LogicalLine(
        val text: String,
        val localStart: Int,
        val localEnd: Int
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    private val density: Float
        get() = latinIME.resources.displayMetrics.density

    private var latestAnchor: TrackpadAnchorSnapshot? = null
    private var startSnapshot: TrackpadAnchorSnapshot? = null
    private var hasAnchorAtStart = false

    private var active = false
    private var userMoved = false
    private var pointerX = 0f
    private var pointerY = 0f
    private var startX = 0f
    private var startY = 0f
    private var activeCursorHeightPx = 0f

    private var overlayView: TrackpadCursorView? = null
    private var popupWindow: PopupWindow? = null
    private var overlayAttached = false
    private var fadeAnimator: ValueAnimator? = null

    private var pendingAnchorCallback: ((TrackpadAnchorSnapshot) -> Unit)? = null
    private var pendingAnchorTimeout: Runnable? = null

    fun resetInputState() {
        latestAnchor = null
        cancelPendingSnap()
        if (active) {
            onTrackpadEnd(commit = false)
        }
    }

    fun onStartInputView() {
        latestAnchor = null
        cancelPendingSnap()
        requestExtendedCursorUpdates(monitor = true, immediate = true)
    }

    fun onUpdateCursorAnchorInfo(info: CursorAnchorInfo?) {
        if (info == null) return
        val snapshot = extractSnapshot(info)
        latestAnchor = snapshot

        if (active && snapshot.hasVisibleInsertion) {
            val anchorCenterY = (snapshot.insertionTop + snapshot.insertionBottom) * 0.5f
            if (!userMoved) {
                hasAnchorAtStart = true
                startSnapshot = snapshot
                startX = snapshot.insertionX
                startY = anchorCenterY
                activeCursorHeightPx = snapshot.cursorHeightPx
                pointerX = startX
                pointerY = startY
                overlayView?.setState(pointerX, pointerY, activeCursorHeightPx, overlayViewAlphaFallback())
            } else if (!hasAnchorAtStart) {
                // Backfill starting anchor if user started dragging before immediate callback arrived
                val dxFromFallback = pointerX - startX
                val dyFromFallback = pointerY - startY
                hasAnchorAtStart = true
                startSnapshot = snapshot
                startX = snapshot.insertionX
                startY = anchorCenterY
                activeCursorHeightPx = snapshot.cursorHeightPx
                pointerX = startX + dxFromFallback
                pointerY = startY + dyFromFallback
                overlayView?.setState(pointerX, pointerY, activeCursorHeightPx, overlayViewAlphaFallback())
            }
        }

        val cb = pendingAnchorCallback
        if (cb != null && snapshot.hasVisibleInsertion) {
            cb(snapshot)
        }
    }

    fun onTrackpadStart() {
        cancelPendingSnap()
        requestExtendedCursorUpdates(monitor = true, immediate = true)

        val (screenW, screenH) = getScreenSizePx()
        val kbdTopY = getKeyboardTopScreenY(screenH)
        val snap = latestAnchor
        val liveSelStart = latinIME.currentInputConnection
            ?.let { InputConnectionUtil.extractSelection(it, 0).first }
            ?: -1
        val snapMatchesLiveSel = snap == null ||
            snap.selectionStart < 0 ||
            liveSelStart < 0 ||
            snap.selectionStart == liveSelStart

        if (snap != null && snap.hasVisibleInsertion && snapMatchesLiveSel &&
            System.currentTimeMillis() - snap.timestampMs < 30_000L
        ) {
            hasAnchorAtStart = true
            startSnapshot = snap
            startX = snap.insertionX.coerceIn(4f * density, screenW - 4f * density)
            startY = ((snap.insertionTop + snap.insertionBottom) * 0.5f)
                .coerceIn(12f * density, (kbdTopY - 4f * density).coerceAtLeast(24f * density))
            activeCursorHeightPx = snap.cursorHeightPx
        } else {
            hasAnchorAtStart = false
            startSnapshot = snap
            startX = screenW * 0.5f
            startY = (kbdTopY - 120f * density).coerceAtLeast(screenH * 0.25f)
            activeCursorHeightPx = 24f * density
        }

        pointerX = startX
        pointerY = startY
        userMoved = false
        active = true

        showOverlay()
    }

    fun onTrackpadMove(dxPx: Float, dyPx: Float, dtMs: Long) {
        if (!active) return
        if (abs(dxPx) > 0.5f || abs(dyPx) > 0.5f) {
            userMoved = true
        }

        val d = density
        val dxDp = dxPx / d
        val dyDp = dyPx / d
        val dt = dtMs.coerceAtLeast(1L)
        val speed = hypot(dxDp, dyDp) / dt.toFloat()
        val gain = 1.45f + 1.55f * ((speed - 0.08f) / 0.70f).coerceIn(0f, 1f)

        val (screenW, screenH) = getScreenSizePx()
        val edgeMargin = 8f * d
        val topMargin = 16f * d
        val kbdTopY = getKeyboardTopScreenY(screenH)
        val editorBottom = latestAnchor?.editorBoundsScreen?.bottom ?: 0f
        val maxY = maxOf(kbdTopY - 4f * d, editorBottom).coerceIn(topMargin + 16f * d, screenH - 8f * d)

        pointerX = (pointerX + dxPx * gain).coerceIn(edgeMargin, screenW - edgeMargin)
        pointerY = (pointerY + dyPx * gain).coerceIn(topMargin, maxY)
        overlayView?.updatePosition(pointerX, pointerY)
    }

    fun onTrackpadEnd(commit: Boolean) {
        if (!active && !overlayAttached) return

        val wasActive = active
        val didMove = userMoved && hypot(pointerX - startX, pointerY - startY) >= 2.5f * density
        val releaseX = pointerX
        val releaseY = pointerY
        val snapAtStart = startSnapshot
        val validStartAnchor = hasAnchorAtStart

        active = false
        userMoved = false
        hasAnchorAtStart = false
        startSnapshot = null

        hideOverlay()

        if (!wasActive || !commit || !didMove) {
            requestExtendedCursorUpdates(monitor = true, immediate = true)
            return
        }

        placeOriginalCursorAt(releaseX, releaseY, snapAtStart, validStartAnchor)
    }

    fun destroy() {
        cancelPendingSnap()
        fadeAnimator?.cancel()
        fadeAnimator = null
        removeOverlayImmediately()
        active = false
    }

    private fun finishPlacementAndRestoreMonitor() {
        requestExtendedCursorUpdates(monitor = true, immediate = true)
        latinIME.imeManager.getActiveIME(Settings.getInstance().current).onUpWithPointerActive()
    }

    private fun placeOriginalCursorAt(
        releaseX: Float,
        releaseY: Float,
        snapAtStart: TrackpadAnchorSnapshot?,
        validStartAnchor: Boolean
    ) {
        val activeIme = latinIME.imeManager.getActiveIME(Settings.getInstance().current)

        if (!validStartAnchor || snapAtStart == null) {
            // Fallback for editors that do not report CursorAnchorInfo
            val d = density
            val vSteps = ((releaseY - startY) / (17f * d)).roundToInt()
            val hSteps = ((releaseX - startX) / (7.5f * d)).roundToInt()
            if (vSteps != 0) activeIme.onMovePointerVertical(vSteps, null)
            if (hSteps != 0) activeIme.onMovePointer(hSteps, false, null)
            finishPlacementAndRestoreMonitor()
            return
        }

        val lines = snapAtStart.visibleLinesScreen
        val lineH = if (lines.size >= 2) {
            ((lines.last().centerY() - lines.first().centerY()) / (lines.size - 1))
                .coerceAtLeast(16f * density)
        } else {
            (snapAtStart.cursorHeightPx * 1.15f).coerceAtLeast(18f * density)
        }
        val anchorCenterY = (snapAtStart.insertionTop + snapAtStart.insertionBottom) * 0.5f
        val editorBounds = snapAtStart.editorBoundsScreen
        val clippedTop = editorBounds != null && lines.isNotEmpty() &&
            lines.first().top < editorBounds.top - 4f * density
        val clippedBottom = editorBounds != null && lines.isNotEmpty() &&
            lines.last().bottom > editorBounds.bottom + 4f * density

        val startLineIdx: Int
        val vSteps: Int
        val targetLineRect: RectF?
        val anchorOutsideLines = lines.isNotEmpty() && (
            anchorCenterY < lines.first().top - lineH * 0.35f ||
                anchorCenterY > lines.last().bottom + lineH * 0.35f
            )
        if (anchorOutsideLines) {
            startLineIdx = findClosestLineIndex(lines, anchorCenterY)
            if (releaseY >= lines.first().top - lineH * 0.35f &&
                releaseY <= lines.last().bottom + lineH * 0.35f
            ) {
                val targetLineIdx = findClosestLineIndex(lines, releaseY)
                vSteps = ((lines[targetLineIdx].centerY() - anchorCenterY) / lineH).roundToInt()
                targetLineRect = lines[targetLineIdx]
            } else {
                vSteps = ((releaseY - anchorCenterY) / lineH).roundToInt()
                targetLineRect = null
            }
        } else if (lines.size >= 2) {
            startLineIdx = findClosestLineIndex(lines, anchorCenterY)
            if (releaseY < lines.first().top - lineH * 0.35f) {
                if (clippedTop) {
                    val extraUp = ((lines.first().centerY() - releaseY) / lineH).roundToInt()
                    vSteps = -startLineIdx - extraUp
                    targetLineRect = null
                } else {
                    vSteps = -startLineIdx
                    targetLineRect = lines.first()
                }
            } else if (releaseY > lines.last().bottom + lineH * 0.35f) {
                if (clippedBottom) {
                    val extraDown = ((releaseY - lines.last().centerY()) / lineH).roundToInt()
                    vSteps = (lines.lastIndex - startLineIdx) + extraDown
                    targetLineRect = null
                } else {
                    vSteps = lines.lastIndex - startLineIdx
                    targetLineRect = lines.last()
                }
            } else {
                val targetLineIdx = findClosestLineIndex(lines, releaseY)
                vSteps = targetLineIdx - startLineIdx
                targetLineRect = lines[targetLineIdx]
            }
        } else if (lines.size == 1) {
            startLineIdx = 0
            val outAbove = releaseY < lines[0].top - lineH * 0.35f
            val outBelow = releaseY > lines[0].bottom + lineH * 0.35f
            if ((outAbove && clippedTop) || (outBelow && clippedBottom)) {
                vSteps = ((releaseY - anchorCenterY) / lineH).roundToInt()
                targetLineRect = if (vSteps == 0) lines[0] else null
            } else {
                vSteps = 0
                targetLineRect = lines[0]
            }
        } else {
            startLineIdx = 0
            vSteps = ((releaseY - anchorCenterY) / lineH).roundToInt()
            targetLineRect = null
        }

        // Attempt single-shot exact cursor placement (moves real cursor ONCE, zero intermediate flash)
        if (!anchorOutsideLines && tryDirectOneShotPlacement(
                activeIme = activeIme,
                snapAtStart = snapAtStart,
                startLineIdx = startLineIdx,
                vSteps = vSteps,
                targetLineRect = targetLineRect,
                releaseX = releaseX
            )
        ) {
            finishPlacementAndRestoreMonitor()
            return
        }

        if (vSteps != 0) {
            val startSel = snapAtStart.selectionStart
            activeIme.onMovePointerVertical(vSteps, null)
            awaitMovedAnchor(
                prevSel = startSel,
                prevY = anchorCenterY,
                requestImmediate = false,
                timeoutMs = 160L
            ) { landedAnchor ->
                activeIme.syncCursorSelection(landedAnchor?.selectionStart ?: -1)
                val anchorToUse = landedAnchor ?: latestAnchor ?: snapAtStart
                snapHorizontalSingleStep(anchorToUse, releaseX, targetLineRect)
            }
        } else {
            snapHorizontalSingleStep(snapAtStart, releaseX, targetLineRect)
        }
    }

    /**
     * Resolves exact line & character offset in one shot without moving the visible cursor twice.
     */
    private fun tryDirectOneShotPlacement(
        activeIme: org.futo.inputmethod.engine.IMEInterface,
        snapAtStart: TrackpadAnchorSnapshot,
        startLineIdx: Int,
        vSteps: Int,
        targetLineRect: RectF?,
        releaseX: Float
    ): Boolean {
        val ic = latinIME.currentInputConnection ?: return false
        if (targetLineRect == null) return false

        val startSel = if (snapAtStart.selectionStart >= 0) {
            snapAtStart.selectionStart
        } else {
            InputConnectionUtil.extractSelection(ic, 0).first
        }
        if (startSel < 0) return false

        val beforeRaw = ic.getTextBeforeCursor(2000, 0)?.toString() ?: return false
        val afterRaw = ic.getTextAfterCursor(2000, 0)?.toString() ?: return false
        val baseGlobal = startSel - beforeRaw.length
        if (baseGlobal < 0) return false

        val fullText = beforeRaw + afterRaw
        val logicalLines = splitLogicalLines(fullText)
        val cursorLocal = beforeRaw.length
        val startLogIdx = logicalLines.indexOfFirst {
            cursorLocal >= it.localStart && cursorLocal <= it.localEnd
        }
        if (startLogIdx < 0) return false

        val targetLogIdx = startLogIdx + vSteps
        val lines = snapAtStart.visibleLinesScreen
        val targetVisIdx = startLineIdx + vSteps
        if (targetVisIdx !in lines.indices) return false

        val paint = buildTextPaint(snapAtStart)

        val unwrappedOk = run {
            if (targetLogIdx !in logicalLines.indices) return@run false
            if (targetLogIdx == 0 && baseGlobal > 0 && beforeRaw.length >= 2000) return@run false
            if (targetLogIdx == logicalLines.lastIndex && afterRaw.length >= 2000) return@run false

            // Verify every logical line between start and target maps 1:1 to a visible line
            val stepRange = if (vSteps >= 0) 0..vSteps else vSteps..0
            for (step in stepRange) {
                val lIdx = startLogIdx + step
                val vIdx = startLineIdx + step
                if (lIdx !in logicalLines.indices || vIdx !in lines.indices) return@run false
                val lText = logicalLines[lIdx].text
                if (isBidiText(lText)) return@run false
                val visW = lines[vIdx].width()
                if (lText.isEmpty()) {
                    if (visW > 12f * density) return@run false
                } else {
                    if (visW < 2f * density) return@run false
                    val paintW = paint.measureText(lText)
                    val ratio = paintW / visW
                    if (ratio < 0.68f || ratio > 1.45f) return@run false
                }
            }

            // Cross-check cursor position on the starting line to rule out wrapped-line ambiguity
            val startLog = logicalLines[startLogIdx]
            val startRect = lines[startLineIdx]
            val cursorInStartLine = (cursorLocal - startLog.localStart).coerceIn(0, startLog.text.length)
            if (startLog.text.isNotEmpty()) {
                val startPaintW = paint.measureText(startLog.text)
                val startScale = if (startPaintW > 1f && startRect.width() > 1f) {
                    startRect.width() / startPaintW
                } else {
                    1f
                }
                val expectedStartX = startRect.left +
                    paint.measureText(startLog.text, 0, cursorInStartLine) * startScale
                if (abs(expectedStartX - snapAtStart.insertionX) > 18f * density) {
                    return@run false
                }
            }
            true
        }

        if (unwrappedOk) {
            val targetLog = logicalLines[targetLogIdx]
            val desiredX = releaseX.coerceIn(targetLineRect.left, targetLineRect.right)
            val offsetInLine = findClosestOffsetInLine(
                lineText = targetLog.text,
                lineLeft = targetLineRect.left,
                lineRight = targetLineRect.right,
                desiredX = desiredX,
                paint = paint
            )
            val targetGlobalSel = baseGlobal + targetLog.localStart + offsetInLine

            if (targetGlobalSel == startSel) return true
            return activeIme.moveCursorToPosition(targetGlobalSel)
        }

        return tryWrappedOneShotPlacement(
            activeIme = activeIme,
            snapAtStart = snapAtStart,
            fullText = fullText,
            baseGlobal = baseGlobal,
            beforeLen = beforeRaw.length,
            afterLen = afterRaw.length,
            cursorLocal = cursorLocal,
            startSel = startSel,
            startLineIdx = startLineIdx,
            targetVisIdx = targetVisIdx,
            targetLineRect = targetLineRect,
            releaseX = releaseX,
            paint = paint
        )
    }

    private fun tryWrappedOneShotPlacement(
        activeIme: org.futo.inputmethod.engine.IMEInterface,
        snapAtStart: TrackpadAnchorSnapshot,
        fullText: String,
        baseGlobal: Int,
        beforeLen: Int,
        afterLen: Int,
        cursorLocal: Int,
        startSel: Int,
        startLineIdx: Int,
        targetVisIdx: Int,
        targetLineRect: RectF,
        releaseX: Float,
        paint: TextPaint
    ): Boolean {
        if (baseGlobal != 0 || beforeLen >= 2000 || afterLen >= 2000) return false
        if (isBidiText(fullText)) return false
        val editorBounds = snapAtStart.editorBoundsScreen ?: return false
        val lines = snapAtStart.visibleLinesScreen
        if (lines.isEmpty() || startLineIdx !in lines.indices || targetVisIdx !in lines.indices) return false

        val leftPad = (lines.first().left - editorBounds.left).coerceAtLeast(0f)
        val contentWidth = (editorBounds.width() - 2f * leftPad).roundToInt()
        if (contentWidth <= 10) return false

        val layout = StaticLayout.Builder.obtain(fullText, 0, fullText.length, paint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()

        if (layout.lineCount != lines.size) return false
        for (i in 0 until layout.lineCount) {
            val layoutW = layout.getLineRight(i) - layout.getLineLeft(i)
            val visW = lines[i].width()
            if (abs(layoutW - visW) > 8f * density) return false
        }

        val startPrimaryX = lines[startLineIdx].left +
            (layout.getPrimaryHorizontal(cursorLocal) - layout.getLineLeft(startLineIdx))
        if (abs(startPrimaryX - snapAtStart.insertionX) > 8f * density) return false

        val lineStart = layout.getLineStart(targetVisIdx)
        val lineEnd = layout.getLineVisibleEnd(targetVisIdx).coerceAtLeast(lineStart)
        val lineText = fullText.substring(lineStart, lineEnd)
        val desiredX = releaseX.coerceIn(targetLineRect.left, targetLineRect.right)
        val offsetInLine = findClosestOffsetInLine(
            lineText = lineText,
            lineLeft = targetLineRect.left,
            lineRight = targetLineRect.right,
            desiredX = desiredX,
            paint = paint
        )
        val targetGlobalSel = lineStart + offsetInLine

        if (targetGlobalSel == startSel) return true
        return activeIme.moveCursorToPosition(targetGlobalSel)
    }

    private fun snapHorizontalSingleStep(
        anchor: TrackpadAnchorSnapshot,
        releaseX: Float,
        targetLineRect: RectF?
    ) {
        val activeIme = latinIME.imeManager.getActiveIME(Settings.getInstance().current)
        val ic = latinIME.currentInputConnection
        if (ic == null || !anchor.hasVisibleInsertion) {
            finishPlacementAndRestoreMonitor()
            return
        }

        val desiredX = when {
            targetLineRect != null -> releaseX.coerceIn(targetLineRect.left, targetLineRect.right)
            anchor.editorBoundsScreen != null ->
                releaseX.coerceIn(anchor.editorBoundsScreen.left, anchor.editorBoundsScreen.right)
            else -> releaseX
        }

        val beforeRaw = ic.getTextBeforeCursor(400, 0)?.toString() ?: ""
        val afterRaw = ic.getTextAfterCursor(400, 0)?.toString() ?: ""
        val lastNl = beforeRaw.lastIndexOf('\n')
        val lineBefore = if (lastNl >= 0) beforeRaw.substring(lastNl + 1) else beforeRaw
        val firstNl = afterRaw.indexOf('\n')
        val lineAfter = if (firstNl >= 0) afterRaw.substring(0, firstNl) else afterRaw

        val paint = buildTextPaint(anchor)
        val deltaX = desiredX - anchor.insertionX
        val lineText = lineBefore + lineAfter

        // If the full logical line matches targetLineRect (unwrapped LTR), use calibrated direct index
        if (targetLineRect != null && !isBidiText(lineText)) {
            val visW = targetLineRect.width()
            val paintW = if (lineText.isEmpty()) 0f else paint.measureText(lineText)
            val fitsLine = (lineText.isEmpty() && visW <= 12f * density) ||
                (visW >= 2f * density && paintW / visW in 0.68f..1.45f)
            if (fitsLine) {
                val offsetInLine = findClosestOffsetInLine(
                    lineText = lineText,
                    lineLeft = targetLineRect.left,
                    lineRight = targetLineRect.right,
                    desiredX = desiredX,
                    paint = paint
                )
                val targetLocalDelta = offsetInLine - lineBefore.length
                val anchorSel = anchor.selectionStart
                if (anchorSel >= 0 && activeIme.moveCursorToPosition(anchorSel + targetLocalDelta)) {
                    finishPlacementAndRestoreMonitor()
                    return
                }
            }
        }

        val maxLeftPx = if (targetLineRect != null) {
            (anchor.insertionX - targetLineRect.left).coerceAtLeast(0f)
        } else {
            Float.MAX_VALUE
        }
        val maxRightPx = if (targetLineRect != null) {
            (targetLineRect.right - anchor.insertionX).coerceAtLeast(0f)
        } else {
            Float.MAX_VALUE
        }

        val clusterSteps = computeClosestClusterSteps(
            lineBefore = lineBefore,
            lineAfter = lineAfter,
            deltaX = deltaX,
            maxLeftPx = maxLeftPx,
            maxRightPx = maxRightPx,
            paint = paint
        )

        if (clusterSteps != 0) {
            activeIme.onMovePointer(clusterSteps, false, null)
        }
        finishPlacementAndRestoreMonitor()
    }

    private fun findClosestOffsetInLine(
        lineText: String,
        lineLeft: Float,
        lineRight: Float,
        desiredX: Float,
        paint: TextPaint
    ): Int {
        if (lineText.isEmpty()) return 0
        val totalPaintW = paint.measureText(lineText)
        val trueLineW = (lineRight - lineLeft).coerceAtLeast(0f)
        val scale = if (totalPaintW > 1f && trueLineW > 1f) (trueLineW / totalPaintW) else 1f
        val targetPx = (desiredX - lineLeft).coerceIn(0f, trueLineW)

        val iter = BreakIterator.getCharacterInstance()
        iter.setText(lineText)
        var bestIdx = 0
        var bestErr = targetPx
        var pos = 0
        while (pos < lineText.length) {
            var next = iter.following(pos)
            if (next == BreakIterator.DONE) next = lineText.length
            val w = paint.measureText(lineText, 0, next) * scale
            val err = abs(w - targetPx)
            if (err <= bestErr) {
                bestErr = err
                bestIdx = next
            } else if (w > targetPx) {
                break
            }
            pos = next
        }
        return bestIdx
    }

    private fun computeClosestClusterSteps(
        lineBefore: String,
        lineAfter: String,
        deltaX: Float,
        maxLeftPx: Float,
        maxRightPx: Float,
        paint: TextPaint
    ): Int {
        if (abs(deltaX) < 1f) return 0

        if (deltaX < 0f) {
            val targetDist = (-deltaX).coerceAtMost(maxLeftPx)
            if (lineBefore.isEmpty()) return 0
            val iter = BreakIterator.getCharacterInstance()
            iter.setText(lineBefore)
            var bestSteps = 0
            var bestErr = targetDist
            var pos = lineBefore.length
            var clusters = 0
            while (pos > 0) {
                var start = iter.preceding(pos)
                if (start == BreakIterator.DONE) start = maxOf(0, pos - 1)
                clusters++
                // Measure full slice from start to cursor for accurate shaping/kerning
                val sliceW = paint.measureText(lineBefore, start, lineBefore.length)
                if (sliceW > maxLeftPx + 4f * density && clusters > 1) {
                    break
                }
                val err = abs(sliceW - targetDist)
                if (err <= bestErr) {
                    bestErr = err
                    bestSteps = -clusters
                } else if (sliceW > targetDist) {
                    break
                }
                pos = start
            }
            return bestSteps
        } else {
            val targetDist = deltaX.coerceAtMost(maxRightPx)
            if (lineAfter.isEmpty()) return 0
            val iter = BreakIterator.getCharacterInstance()
            iter.setText(lineAfter)
            var bestSteps = 0
            var bestErr = targetDist
            var pos = 0
            val len = lineAfter.length
            var clusters = 0
            while (pos < len) {
                var end = iter.following(pos)
                if (end == BreakIterator.DONE) end = minOf(len, pos + 1)
                clusters++
                val sliceW = paint.measureText(lineAfter, 0, end)
                if (sliceW > maxRightPx + 4f * density && clusters > 1) {
                    break
                }
                val err = abs(sliceW - targetDist)
                if (err <= bestErr) {
                    bestErr = err
                    bestSteps = clusters
                } else if (sliceW > targetDist) {
                    break
                }
                pos = end
            }
            return bestSteps
        }
    }

    private fun buildTextPaint(anchor: TrackpadAnchorSnapshot): TextPaint {
        val estimatedTextSize = (anchor.textSizePx ?: (anchor.cursorHeightPx * 0.78f))
            .coerceIn(10f * density, 56f * density)
        return TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            textSize = estimatedTextSize
            if (anchor.fontFamilyName != null || anchor.textStyle != Typeface.NORMAL) {
                typeface = Typeface.create(anchor.fontFamilyName, anchor.textStyle)
            }
            if (anchor.letterSpacing != 0f) {
                letterSpacing = anchor.letterSpacing
            }
            if (anchor.textScaleX > 0.1f && anchor.textScaleX != 1f) {
                textScaleX = anchor.textScaleX
            }
        }
    }

    private fun splitLogicalLines(text: String): List<LogicalLine> {
        val out = ArrayList<LogicalLine>()
        var lineStart = 0
        for (i in text.indices) {
            if (text[i] == '\n') {
                out.add(LogicalLine(text.substring(lineStart, i), lineStart, i))
                lineStart = i + 1
            }
        }
        out.add(LogicalLine(text.substring(lineStart), lineStart, text.length))
        return out
    }

    private fun isBidiText(text: String): Boolean {
        if (text.isEmpty()) return false
        val chars = text.toCharArray()
        return Bidi.requiresBidi(chars, 0, chars.size)
    }

    private fun findClosestLineIndex(lines: List<RectF>, y: Float): Int {
        var bestIdx = 0
        var bestDist = Float.MAX_VALUE
        for (i in lines.indices) {
            val rect = lines[i]
            val dist = when {
                y < rect.top -> rect.top - y
                y > rect.bottom -> y - rect.bottom
                else -> 0f
            }
            val centerTie = abs(y - rect.centerY()) * 0.001f
            val score = dist + centerTie
            if (score < bestDist) {
                bestDist = score
                bestIdx = i
            }
        }
        return bestIdx
    }

    private fun awaitMovedAnchor(
        prevSel: Int,
        prevY: Float,
        requestImmediate: Boolean,
        timeoutMs: Long,
        onResult: (TrackpadAnchorSnapshot?) -> Unit
    ) {
        cancelPendingSnap()
        pendingAnchorCallback = { snap ->
            val centerY = (snap.insertionTop + snap.insertionBottom) * 0.5f
            if (snap.selectionStart != prevSel || abs(centerY - prevY) > 4f * density) {
                pendingAnchorCallback = null
                pendingAnchorTimeout?.let { mainHandler.removeCallbacks(it) }
                pendingAnchorTimeout = null
                onResult(snap)
            }
        }
        val timeoutRunnable = Runnable {
            if (pendingAnchorCallback != null) {
                pendingAnchorCallback = null
                pendingAnchorTimeout = null
                onResult(null)
            }
        }
        pendingAnchorTimeout = timeoutRunnable
        mainHandler.postDelayed(timeoutRunnable, timeoutMs)
        if (requestImmediate) {
            requestExtendedCursorUpdates(monitor = true, immediate = true)
        }
    }

    private fun cancelPendingSnap() {
        pendingAnchorCallback = null
        pendingAnchorTimeout?.let { mainHandler.removeCallbacks(it) }
        pendingAnchorTimeout = null
    }

    private fun requestExtendedCursorUpdates(monitor: Boolean, immediate: Boolean) {
        val ic = latinIME.currentInputConnection ?: return
        var flags = 0
        if (immediate) flags = flags or InputConnection.CURSOR_UPDATE_IMMEDIATE
        if (monitor) flags = flags or InputConnection.CURSOR_UPDATE_MONITOR
        flags = flags or InputConnection.CURSOR_UPDATE_FILTER_CHARACTER_BOUNDS
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            flags = flags or
                InputConnection.CURSOR_UPDATE_FILTER_INSERTION_MARKER or
                InputConnection.CURSOR_UPDATE_FILTER_EDITOR_BOUNDS
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            flags = flags or InputConnection.CURSOR_UPDATE_FILTER_VISIBLE_LINE_BOUNDS
        }
        if (!ic.requestCursorUpdates(flags) && (immediate || monitor)) {
            var basic = 0
            if (immediate) basic = basic or InputConnection.CURSOR_UPDATE_IMMEDIATE
            if (monitor) basic = basic or InputConnection.CURSOR_UPDATE_MONITOR
            ic.requestCursorUpdates(basic)
        }
    }

    private fun extractSnapshot(info: CursorAnchorInfo): TrackpadAnchorSnapshot {
        val matrix = info.matrix
        val rawX = info.insertionMarkerHorizontal
        val rawTop = info.insertionMarkerTop
        val rawBottom = info.insertionMarkerBottom
        val validCoords = !rawX.isNaN() && !rawTop.isNaN() && !rawBottom.isNaN()

        var screenX = Float.NaN
        var screenTop = Float.NaN
        var screenBottom = Float.NaN
        var cursorH = 24f * density

        if (validCoords) {
            val pts = floatArrayOf(rawX, rawTop, rawX, rawBottom)
            matrix.mapPoints(pts)
            screenX = pts[0]
            screenTop = minOf(pts[1], pts[3])
            screenBottom = maxOf(pts[1], pts[3])
            cursorH = (screenBottom - screenTop).coerceAtLeast(16f * density)
        }

        var editorBoundsScreen: RectF? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val bounds = info.editorBoundsInfo?.editorBounds
            if (bounds != null && !bounds.isEmpty) {
                val mapped = RectF(bounds)
                matrix.mapRect(mapped)
                editorBoundsScreen = mapped
            }
        }

        val visibleLinesScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            info.visibleLineBounds.mapNotNull { rect ->
                // Preserve empty lines (left == right) as long as vertical span is valid
                if (rect.bottom <= rect.top || rect.right < rect.left) null
                else RectF(rect).also { matrix.mapRect(it) }
            }.sortedBy { it.centerY() }
        } else {
            emptyList()
        }

        var textSizePx: Float? = null
        var fontFamilyName: String? = null
        var textStyle = Typeface.NORMAL
        var letterSpacing = 0f
        var textScaleX = 1f
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val ta = info.textAppearanceInfo
            if (ta != null) {
                val rawSize = ta.textSize
                if (rawSize > 0f) {
                    val scaleVals = FloatArray(9)
                    matrix.getValues(scaleVals)
                    val scaleY = hypot(scaleVals[Matrix.MSCALE_Y], scaleVals[Matrix.MSKEW_Y])
                        .let { if (it > 0.01f) it else 1f }
                    textSizePx = rawSize * scaleY
                }
                fontFamilyName = ta.systemFontFamilyName
                textStyle = ta.textStyle
                letterSpacing = ta.letterSpacing
                if (ta.textScaleX > 0f) {
                    textScaleX = ta.textScaleX
                }
            }
        }

        return TrackpadAnchorSnapshot(
            selectionStart = info.selectionStart,
            selectionEnd = info.selectionEnd,
            insertionX = screenX,
            insertionTop = screenTop,
            insertionBottom = screenBottom,
            cursorHeightPx = cursorH,
            hasVisibleInsertion = validCoords,
            editorBoundsScreen = editorBoundsScreen,
            visibleLinesScreen = visibleLinesScreen,
            textSizePx = textSizePx,
            fontFamilyName = fontFamilyName,
            textStyle = textStyle,
            letterSpacing = letterSpacing,
            textScaleX = textScaleX,
            timestampMs = System.currentTimeMillis()
        )
    }

    private fun showOverlay() {
        fadeAnimator?.cancel()
        val anchor = latinIME.composeView ?: return
        val view = overlayView ?: TrackpadCursorView(latinIME).also { overlayView = it }
        val (screenW, screenH) = getScreenSizePx()

        if (!overlayAttached) {
            val pw = popupWindow ?: PopupWindow(
                view,
                screenW,
                screenH,
                false
            ).apply {
                setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                isFocusable = false
                isTouchable = false
                isOutsideTouchable = false
                isClippingEnabled = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    setIsLaidOutInScreen(true)
                }
                animationStyle = 0
                setWindowLayoutType(WindowManager.LayoutParams.TYPE_APPLICATION_SUB_PANEL)
                popupWindow = this
            }
            pw.width = screenW
            pw.height = screenH
            try {
                pw.showAtLocation(anchor, Gravity.NO_GRAVITY, 0, 0)
                overlayAttached = true
            } catch (_: Exception) {
                overlayAttached = false
            }
        }

        view.setState(pointerX, pointerY, activeCursorHeightPx, 0f)
        val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 120L
            interpolator = DecelerateInterpolator()
            addUpdateListener { a ->
                view.setOverlayAlpha(a.animatedValue as Float)
            }
        }
        fadeAnimator = anim
        anim.start()
    }

    private fun hideOverlay() {
        val view = overlayView ?: return
        fadeAnimator?.cancel()
        if (!overlayAttached) return

        val anim = ValueAnimator.ofFloat(1f, 0f).apply {
            duration = 120L
            interpolator = DecelerateInterpolator()
            addUpdateListener { a ->
                view.setOverlayAlpha(a.animatedValue as Float)
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (!active) {
                        removeOverlayImmediately()
                    }
                }
            })
        }
        fadeAnimator = anim
        anim.start()
    }

    private fun removeOverlayImmediately() {
        val pw = popupWindow
        if (pw != null && pw.isShowing) {
            try {
                pw.dismiss()
            } catch (_: Exception) {
            }
        }
        overlayAttached = false
    }

    private fun overlayViewAlphaFallback(): Float {
        val anim = fadeAnimator
        return if (anim != null && anim.isRunning) {
            (anim.animatedValue as? Float) ?: 1f
        } else {
            1f
        }
    }

    private fun getScreenSizePx(): Pair<Int, Int> {
        val dm: DisplayMetrics = latinIME.resources.displayMetrics
        return dm.widthPixels to dm.heightPixels
    }

    private fun getKeyboardTopScreenY(screenH: Int): Float {
        val touchH = latinIME.uixManager.touchableHeight
        if (touchH > 0) {
            val compose = latinIME.composeView
            if (compose != null && compose.isAttachedToWindow) {
                val loc = IntArray(2)
                compose.getLocationOnScreen(loc)
                return (loc[1] + compose.height - touchH).toFloat()
            }
            return (screenH - touchH).toFloat()
        }
        return screenH * 0.6f
    }
}
