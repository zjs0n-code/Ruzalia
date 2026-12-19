/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NuclearSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color = NuclearTheme.colors.backgroundSecondary,
    contentColor: Color = NuclearTheme.colors.contentColorOn(color),
    borderColor: Color = NuclearTheme.colors.border,
    borderWidth: Dp = NuclearTheme.metrics.borderWidth,
    shadow: Boolean = true,
    shadowColor: Color = NuclearTheme.colors.shadow,
    enabled: Boolean = true,
    pressable: Boolean? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    contentAlignment: Alignment = Alignment.TopStart,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val gap = if (shadow) NuclearTheme.metrics.shadowOffset else 0.dp
    val isClickable = onClick != null
    val source = if (isClickable) interactionSource ?: remember { MutableInteractionSource() } else null

    val pressState = rememberNuclearPressState()
    val isPressable = pressable ?: isClickable
    val isPressed = pressState.pressed && enabled && isPressable
    val press: State<Dp> = nuclearPressOffset(isPressed, gap, shadow)

    val faceModifier =
        Modifier
            .nuclearPressObserver(pressState, enabled = shadow && enabled && isPressable)
            .clip(shape)
            .background(color)
            .border(borderWidth, borderColor, shape)
            .then(
                if (onClick != null) {
                    Modifier.combinedClickable(
                        interactionSource = source,
                        indication = null,
                        enabled = enabled,
                        role = Role.Button,
                        onLongClick = onLongClick,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ).padding(contentPadding)

    Layout(
        modifier = modifier.alpha(if (isClickable && !enabled) 0.5f else 1f),
        content = {
            if (shadow) {
                Box(Modifier.background(shadowColor, shape))
            }
            Box(modifier = faceModifier, contentAlignment = contentAlignment) {
                val scope = this
                CompositionLocalProvider(
                    LocalContentColor provides contentColor,
                    LocalNuclearPressParent provides pressState,
                ) {
                    with(scope) { content() }
                }
            }
        },
    ) { measurables, constraints ->
        val gapPx = gap.roundToPx()
        val faceIndex = if (shadow) 1 else 0

        val face = measurables[faceIndex].measure(constraints.offset(-gapPx, -gapPx))
        val shadowPlaceable =
            if (shadow) {
                measurables[0].measure(Constraints.fixed(face.width, face.height))
            } else {
                null
            }

        val pressPx = press.value.roundToPx()
        layout(face.width + gapPx, face.height + gapPx) {
            shadowPlaceable?.place(gapPx, gapPx)
            face.place(pressPx, pressPx)
        }
    }
}

private const val MIN_PRESS_MILLIS = 90L
private const val PRESS_RELEASE_MILLIS = 110

internal val LocalNuclearPressParent = staticCompositionLocalOf<NuclearPressState?> { null }

@Stable
internal class NuclearPressState(
    private val parent: NuclearPressState?,
) {
    var pressed by mutableStateOf(false)
        private set

    fun claim() {
        var ancestor = parent
        while (ancestor != null) {
            ancestor.pressed = false
            ancestor = ancestor.parent
        }
        pressed = true
    }

    fun release() {
        pressed = false
    }
}

@Composable
internal fun rememberNuclearPressState(): NuclearPressState {
    val parent = LocalNuclearPressParent.current
    return remember(parent) { NuclearPressState(parent) }
}

internal fun Modifier.nuclearPressObserver(
    state: NuclearPressState,
    enabled: Boolean,
) = if (!enabled) {
    this
} else {
    pointerInput(state) {
        val slop = viewConfiguration.touchSlop
        while (true) {
            var completed = false
            awaitPointerEventScope {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                state.claim()
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) {
                        completed = true
                        break
                    }
                    if ((change.position - down.position).getDistance() > slop) break
                }
            }
            if (completed) delay(MIN_PRESS_MILLIS)
            state.release()
        }
    }
}

@Composable
internal fun nuclearPressOffset(
    pressed: Boolean,
    gap: Dp,
    shadow: Boolean,
): State<Dp> =
    if (shadow) {
        animateDpAsState(
            targetValue = if (pressed) gap else 0.dp,
            animationSpec = if (pressed) snap() else tween(durationMillis = PRESS_RELEASE_MILLIS),
            label = "nuclearPress",
        )
    } else {
        remember { mutableStateOf(0.dp) }
    }

@Composable
fun Modifier.nuclearBorder(shape: Shape): Modifier = border(NuclearTheme.metrics.borderWidth, NuclearTheme.colors.border, shape)

fun Modifier.nuclearBorder(
    shape: Shape,
    color: Color,
    width: Dp,
) = border(width, color, shape)

fun Modifier.nuclearHardShadow(
    shape: Shape,
    color: Color,
    offset: Dp,
) = drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    val px = offset.toPx()
    translate(left = px, top = px) {
        drawOutline(outline, color = color)
    }
}

fun Modifier.nuclearOutlineOverlay(
    shape: Shape,
    color: Color,
    width: Dp,
) = drawWithContent {
    drawContent()
    val stroke = width.toPx()
    val inset = stroke / 2f
    val outline =
        shape.createOutline(
            Size(
                (size.width - stroke).coerceAtLeast(0f),
                (size.height - stroke).coerceAtLeast(0f),
            ),
            layoutDirection,
            this,
        )
    translate(inset, inset) {
        drawOutline(outline, color = color, style = Stroke(stroke))
    }
}

fun Modifier.bottomRule(
    color: Color,
    width: Dp,
) = drawWithContent {
    drawContent()
    val stroke = width.toPx()
    drawRect(
        color = color,
        topLeft = Offset(0f, size.height - stroke),
        size = Size(size.width, stroke),
    )
}
