package cn.edu.ahtcm.schedule.ui

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/** Horizontal drags turn one page; vertical scrolling and short taps keep their handlers. */
@Composable
internal fun Modifier.periodSwipe(onPrevious: () -> Unit, onNext: () -> Unit): Modifier {
    val previous by rememberUpdatedState(onPrevious)
    val next by rememberUpdatedState(onNext)
    val threshold = with(LocalDensity.current) { 48.dp.toPx() }
    var distance by remember { mutableFloatStateOf(0f) }
    val offset = animateFloatAsState(
        targetValue = distance.coerceIn(-threshold * 2, threshold * 2) * 0.32f,
        animationSpec = if (distance == 0f) spring(dampingRatio = 1f, stiffness = 580f) else snap(),
        label = "period-drag"
    )
    return pointerInput(threshold) {
        detectHorizontalDragGestures(
            onDragStart = { distance = 0f },
            onDragCancel = { distance = 0f },
            onDragEnd = {
                val travel = distance
                distance = 0f
                when {
                    travel > threshold -> previous()
                    travel < -threshold -> next()
                }
            },
            onHorizontalDrag = { change, amount ->
                change.consume()
                distance += amount
            }
        )
    }.graphicsLayer { translationX = offset.value }
}
