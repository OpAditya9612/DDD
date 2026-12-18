package echo.music.iad1tya.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.WavyProgressIndicatorDefaults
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WavySlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
  valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
  onValueChangeFinished: (() -> Unit)? = null,
  colors: SliderColors = SliderDefaults.colors(),
  isPlaying: Boolean = true,
  enabled: Boolean = true,
  strokeWidth: Dp = 4.dp,
  thumbRadius: Dp = 8.dp,
  wavelength: Dp = WavyProgressIndicatorDefaults.LinearDeterminateWavelength,
  waveSpeed: Dp = wavelength,
) {
  val density = LocalDensity.current
  val strokeWidthPx = with(density) { strokeWidth.toPx() }
  val thumbRadiusPx = with(density) { thumbRadius.toPx() }

  val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
  val normalizedValue = ((value - valueRange.start) / span).coerceIn(0f, 1f)

  var isDragging by remember { mutableStateOf(false) }
  var dragValue by remember { mutableFloatStateOf(normalizedValue) }
  val displayValue = if (isDragging) dragValue else normalizedValue

  val activeColor = colors.activeTrackColor
  val inactiveColor = colors.inactiveTrackColor
  val thumbColor = colors.thumbColor
  val containerHeight = maxOf(WavyProgressIndicatorDefaults.LinearContainerHeight, thumbRadius * 2)
  val baseModifier = modifier.fillMaxWidth().height(containerHeight)

  val interactiveModifier =
    if (enabled) {
      baseModifier
        .pointerInput(valueRange) {
          detectTapGestures { offset ->
            val newValue = (offset.x / size.width).coerceIn(0f, 1f)
            onValueChange(valueRange.start + newValue * span)
            onValueChangeFinished?.invoke()
          }
        }
        .pointerInput(valueRange) {
          detectHorizontalDragGestures(
            onDragStart = { offset ->
              isDragging = true
              dragValue = (offset.x / size.width).coerceIn(0f, 1f)
              onValueChange(valueRange.start + dragValue * span)
            },
            onDragEnd = {
              isDragging = false
              onValueChangeFinished?.invoke()
            },
            onDragCancel = { isDragging = false },
            onHorizontalDrag = { _, dragAmount ->
              dragValue = (dragValue + dragAmount / size.width).coerceIn(0f, 1f)
              onValueChange(valueRange.start + dragValue * span)
            },
          )
        }
    } else {
      baseModifier
    }

  Box(modifier = interactiveModifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val centerY = size.height / 2f
      val thumbX = size.width * displayValue
      drawLine(
        color = inactiveColor,
        start = Offset(0f, centerY),
        end = Offset(size.width, centerY),
        strokeWidth = strokeWidthPx,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = activeColor,
        start = Offset(0f, centerY),
        end = Offset(thumbX, centerY),
        strokeWidth = strokeWidthPx,
        cap = StrokeCap.Round,
      )
      drawCircle(color = thumbColor, radius = thumbRadiusPx, center = Offset(thumbX, centerY))
    }
  }
}
