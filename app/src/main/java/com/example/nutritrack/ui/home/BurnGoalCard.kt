package com.example.nutritrack.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritrack.R
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing

/**
 * Compact card showing today's calories burned with a circular progress ring
 * drawn in electric blue against the daily burn goal.
 */
@Composable
fun BurnGoalCard(
    burnedToday: Int,
    goal: Int,
    progress: Float,
    goalMet: Boolean,
    remaining: Int,
    modifier: Modifier = Modifier,
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val ringColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.secondaryContainer
    val description = stringResource(
        R.string.dashboard_burn_description,
        burnedToday,
        goal,
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(RING_SIZE),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(RING_SIZE)
                        .semantics { contentDescription = description },
                ) {
                    val strokeWidth = RING_STROKE.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    if (clampedProgress > 0f) {
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * clampedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = burnedToday.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = stringResource(R.string.dashboard_burn_unit),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.width(Spacing.lg))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.dashboard_burn_today),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.dashboard_burn_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .padding(top = Spacing.xs)
                        .semantics { heading() },
                )
                Text(
                    text = stringResource(
                        R.string.dashboard_burn_goal_value,
                        burnedToday,
                        goal,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.xs),
                )
                Surface(
                    shape = CircleShape,
                    color = if (goalMet) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    modifier = Modifier.padding(top = Spacing.sm),
                ) {
                    Text(
                        text = if (goalMet) {
                            stringResource(R.string.dashboard_burn_goal_met)
                        } else {
                            stringResource(R.string.dashboard_burn_remaining, remaining)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (goalMet) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BurnGoalCardPreview() {
    NutriTrackTheme {
        BurnGoalCard(
            burnedToday = 320,
            goal = 500,
            progress = 0.64f,
            goalMet = false,
            remaining = 180,
            modifier = Modifier.padding(Spacing.lg),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BurnGoalCardGoalMetPreview() {
    NutriTrackTheme {
        BurnGoalCard(
            burnedToday = 640,
            goal = 500,
            progress = 1f,
            goalMet = true,
            remaining = 0,
            modifier = Modifier.padding(Spacing.lg),
        )
    }
}

private val RING_SIZE = 94.dp
private val RING_STROKE = 10.dp
