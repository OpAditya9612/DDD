package echo.music.iad1tya.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.ThumbnailCornerRadius

private val StaticBarFractions = floatArrayOf(0.55f, 0.95f, 0.70f, 0.45f)

@Composable
fun PlayingIndicator(
  color: Color,
  modifier: Modifier = Modifier,
  bars: Int = 3,
  barWidth: Dp = 4.dp,
  cornerRadius: Dp = ThumbnailCornerRadius,
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(5.dp),
    verticalAlignment = Alignment.Bottom,
    modifier = modifier,
  ) {
    repeat(bars) { idx ->
      val fraction = StaticBarFractions[idx % StaticBarFractions.size]
      Canvas(modifier = Modifier.fillMaxHeight().width(barWidth)) {
        val barH = size.height * fraction
        drawRoundRect(
          color = color,
          topLeft = Offset(0f, size.height - barH),
          size = size.copy(height = barH),
          cornerRadius = CornerRadius(cornerRadius.toPx()),
        )
      }
    }
  }
}

@Composable
fun PlayingIndicatorBox(
  modifier: Modifier = Modifier,
  isActive: Boolean,
  playWhenReady: Boolean,
  color: Color = Color.White,
) {
  if (!isActive) return
  Box(contentAlignment = Alignment.Center, modifier = modifier) {
    if (playWhenReady) {
      PlayingIndicator(color = color, modifier = Modifier.height(24.dp))
    } else {
      Icon(
        painter = painterResource(R.drawable.play),
        contentDescription = null,
        tint = color,
      )
    }
  }
}
