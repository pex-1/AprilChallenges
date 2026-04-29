import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.aprilminichallenges.ui.theme.TextPrimary

private val OVERLAY_COLOR = Color.Black.copy(alpha = 0.6f)
private val CUTOUT_PADDING = 8.dp
private val TOOLTIP_WIDTH = 220.dp
private val TRIANGLE_SIZE = 10.dp

data class ElementBounds(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 0f,
    val bottom: Float = 0f,
) {
    val centerX get() = (left + right) / 2f
    val centerY get() = (top + bottom) / 2f
    val isEmpty get() = left == 0f && right == 0f
}

fun Modifier.tourTarget(onBounds: (ElementBounds) -> Unit): Modifier =
    this.onGloballyPositioned { coords ->
        val r = coords.boundsInWindow()
        onBounds(ElementBounds(r.left, r.top, r.right, r.bottom))
    }

enum class TooltipPlacement { BELOW, ABOVE, LEFT }

@Composable
fun TourOverlay(
    highlightBounds: ElementBounds,
    stepLabel: String,
    description: String,
    buttonLabel: String,
    tooltipPlacement: TooltipPlacement = TooltipPlacement.BELOW,
    onAction: () -> Unit,
) {
    val density = LocalDensity.current
    val padPx = with(density) { CUTOUT_PADDING.toPx() }
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
    val tooltipWidthPx = with(density) { TOOLTIP_WIDTH.toPx() }
    val tooltipHeightPx = with(density) { 148.dp.toPx() }
    val gap = with(density) { 16.dp.toPx() }
    val trianglePx = with(density) { TRIANGLE_SIZE.toPx() }

    // Determine actual placement — override if not enough room
    val placement = when (tooltipPlacement) {
        TooltipPlacement.LEFT -> TooltipPlacement.LEFT
        else -> {
            val spaceBelow = screenHeightPx - highlightBounds.bottom - gap
            if (spaceBelow < tooltipHeightPx) TooltipPlacement.ABOVE else TooltipPlacement.BELOW
        }
    }

    // Compute tooltip top-left in screen px
    val tooltipTop: Float
    val tooltipLeft: Float
    when (placement) {
        TooltipPlacement.BELOW -> {
            tooltipTop = highlightBounds.bottom + gap + trianglePx
            // Center under highlight, clamp to screen edges
            tooltipLeft = (highlightBounds.centerX - tooltipWidthPx / 2f)
                .coerceIn(8f, screenWidthPx - tooltipWidthPx - 8f)
        }

        TooltipPlacement.ABOVE -> {
            tooltipTop = highlightBounds.top - gap - trianglePx - tooltipHeightPx
            tooltipLeft = (highlightBounds.centerX - tooltipWidthPx / 2f)
                .coerceIn(8f, screenWidthPx - tooltipWidthPx - 8f)
        }

        TooltipPlacement.LEFT -> {
            // Align tooltip so its right edge is left of the highlight
            tooltipLeft = (highlightBounds.left - gap - trianglePx - tooltipWidthPx)
                .coerceAtLeast(8f)
            // Vertically center on the highlight, but never go above 80px (status bar + top bar)
            tooltipTop = (highlightBounds.centerY - tooltipHeightPx / 2f)
                .coerceIn(80f, screenHeightPx - tooltipHeightPx - 8f)
        }
    }

    // Triangle tip position (absolute screen coords)
    val triangleTipX: Float
    val triangleTipY: Float
    when (placement) {
        TooltipPlacement.BELOW -> {
            triangleTipX = highlightBounds.centerX
            triangleTipY = highlightBounds.bottom + gap
        }

        TooltipPlacement.ABOVE -> {
            triangleTipX = highlightBounds.centerX
            triangleTipY = highlightBounds.top - gap
        }

        TooltipPlacement.LEFT -> {
            triangleTipX = highlightBounds.left - gap
            triangleTipY = highlightBounds.centerY
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // Dimmed overlay with cutout
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cutout = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(
                            left = highlightBounds.left - padPx,
                            top = highlightBounds.top - padPx,
                            right = highlightBounds.right + padPx,
                            bottom = highlightBounds.bottom + padPx,
                        ),
                        cornerRadius = CornerRadius(12.dp.toPx())
                    )
                )
            }
            clipPath(cutout, clipOp = ClipOp.Difference) {
                drawRect(color = OVERLAY_COLOR)
            }

            // Triangle pointer drawn on the canvas (sits between highlight and card)
            val cardColor = Color.White
            val triPath = Path()
            when (placement) {
                TooltipPlacement.BELOW -> {
                    // Triangle points UP toward the highlight
                    triPath.moveTo(triangleTipX, triangleTipY)
                    triPath.lineTo(triangleTipX - trianglePx, triangleTipY + trianglePx)
                    triPath.lineTo(triangleTipX + trianglePx, triangleTipY + trianglePx)
                }

                TooltipPlacement.ABOVE -> {
                    // Triangle points DOWN toward the highlight
                    triPath.moveTo(triangleTipX, triangleTipY)
                    triPath.lineTo(triangleTipX - trianglePx, triangleTipY - trianglePx)
                    triPath.lineTo(triangleTipX + trianglePx, triangleTipY - trianglePx)
                }

                TooltipPlacement.LEFT -> {
                    // Triangle points RIGHT toward the highlight
                    triPath.moveTo(triangleTipX, triangleTipY)
                    triPath.lineTo(triangleTipX - trianglePx, triangleTipY - trianglePx)
                    triPath.lineTo(triangleTipX - trianglePx, triangleTipY + trianglePx)
                }
            }
            triPath.close()
            drawPath(triPath, color = cardColor)
        }

        // Tooltip card
        if (!highlightBounds.isEmpty) {
            val tooltipTopDp = with(density) { tooltipTop.toDp() }
            val tooltipLeftDp = with(density) { tooltipLeft.toDp() }

            Card(
                modifier = Modifier
                    .width(TOOLTIP_WIDTH)
                    .absoluteOffset(
                        x = tooltipLeftDp,
                        y = tooltipTopDp + (if (buttonLabel == "Finish") 22.dp else 0.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stepLabel,
                        style = LocalTypography.current.caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = description,
                        style = LocalTypography.current.body,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = onAction,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TextPrimary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        )
                    ) {
                        Text(text = buttonLabel)
                    }
                }
            }
        }
    }
}
