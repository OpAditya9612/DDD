package echo.music.iad1tya.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun SquigglySlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
  onValueChangeFinished: (() -> Unit)? = null,
  colors: SliderColors = SliderDefaults.colors(),
  isPlaying: Boolean = true,
) {
  val primaryColor = colors.activeTrackColor
  val inactiveColor = primaryColor.copy(alpha = 0.30f)

  var isDragging by remember { mutableStateOf(false) }
  var dragPosition by remember { mutableFloatStateOf(value) }

  val currentValue = if (isDragging) dragPosition else value
  val duration = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
  val progress = ((currentValue - valueRange.start) / duration).coerceIn(0f, 1f)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(48.dp)
        .then(
          if (enabled) {
            Modifier.pointerInput(valueRange) {
                detectTapGestures { offset ->
                  val newPosition = (offset.x / size.width).coerceIn(0f, 1f) * duration
                  onValueChange(valueRange.start + newPosition)
                  onValueChangeFinished?.invoke()
                }
              }
              .pointerInput(valueRange) {
                detectDragGestures(
                  onDragStart = { offset ->
                    isDragging = true
                    val newPosition = (offset.x / size.width).coerceIn(0f, 1f) * duration
                    dragPosition = valueRange.start + newPosition
                    onValueChange(dragPosition)
                  },
                  onDragEnd = {
                    isDragging = false
                    onValueChangeFinished?.invoke()
                  },
                  onDragCancel = { isDragging = false },
                  onDrag = { change, _ ->
                    change.consume()
                    val newPosition = (change.position.x / size.width).coerceIn(0f, 1f) * duration
                    dragPosition = valueRange.start + newPosition
                    onValueChange(dragPosition)
                  },
                )
              }
          } else {
            Modifier
          },
        ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxWidth().height(48.dp)) {
      val strokeWidth = 5.dp.toPx()
      val centerY = size.height / 2f
      val progressX = size.width * progress

      drawLine(
        color = inactiveColor,
        start = Offset(0f, centerY),
        end = Offset(size.width, centerY),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = primaryColor,
        start = Offset(0f, centerY),
        end = Offset(progressX, centerY),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
      )
      val barHalfHeight = 9.dp.toPx()
      drawLine(
        color = primaryColor,
        start = Offset(progressX, centerY - barHalfHeight),
        end = Offset(progressX, centerY + barHalfHeight),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
      )
    }
  }
}
