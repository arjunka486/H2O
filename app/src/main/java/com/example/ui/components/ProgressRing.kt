package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.RingTrack
import kotlin.math.roundToInt

/**
 * Flat circular progress ring with zero gradients.
 * Visual sweep caps at 100%, while the centered number always shows the actual total.
 */
@Composable
fun ActivityProgressRing(
    activeMinutes: Int,
    goalMinutes: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 176.dp,
    strokeWidth: Dp = 16.dp
) {
    val safeGoal = goalMinutes.coerceAtLeast(1)
    val cappedFraction = (activeMinutes.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = cappedFraction,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "activity_ring_sweep"
    )
    val rawPercent = ((activeMinutes.toFloat() / safeGoal.toFloat()) * 100f).roundToInt()
    val a11yDescription = stringResource(
        R.string.progress_ring_content_description,
        activeMinutes,
        safeGoal,
        rawPercent
    )

    val trackColor = RingTrack
    val progressColor = if (activeMinutes >= safeGoal) LimeAccent else MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .size(ringSize)
            .semantics(mergeDescendants = true) {
                contentDescription = a11yDescription
            }
            .testTag("activity_progress_ring"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f)
            )
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (animatedFraction > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = animatedFraction * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = activeMinutes.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.testTag("today_active_minutes_value")
            )
            Text(
                text = stringResource(R.string.active_minutes_unit),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
