package echo.music.iad1tya.ui.screens.ambient

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import echo.music.iad1tya.models.MediaMetadata
import echo.music.iad1tya.ui.theme.isNothingTheme
import echo.music.iad1tya.ui.theme.nothing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AmbientGlowBackground(mediaMetadata: MediaMetadata?, modifier: Modifier = Modifier) {
  val isNothing = MaterialTheme.isNothingTheme
  var gradientColors by remember { mutableStateOf<List<Color>>(emptyList()) }
  val context = LocalContext.current

  LaunchedEffect(mediaMetadata?.id, isNothing) {
    if (isNothing) return@LaunchedEffect
    val url = mediaMetadata?.thumbnailUrl ?: return@LaunchedEffect

    withContext(Dispatchers.IO) {
      val request =
        ImageRequest.Builder(context).data(url).size(32, 32).allowHardware(false).build()

      val result = runCatching { context.imageLoader.execute(request) }.getOrNull()
      val bitmap = result?.image?.toBitmap() ?: return@withContext
      val fallbackColor = Color.DarkGray.toArgb()
      val palette =
        Palette.from(bitmap).maximumColorCount(4).resizeBitmapArea(32 * 32).generate()

      val primary = Color(palette.getVibrantColor(palette.getMutedColor(fallbackColor)))
      val secondary = Color(palette.getDarkMutedColor(palette.getDarkVibrantColor(fallbackColor)))

      withContext(Dispatchers.Main) { gradientColors = listOf(primary, secondary) }
    }
  }

  if (isNothing) {
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.nothing.canvas))
    return
  }

  AnimatedContent(
    targetState = gradientColors,
    transitionSpec = { fadeIn(tween(500)) togetherWith fadeOut(tween(500)) },
    label = "GlowAnimatedContent",
    modifier = modifier,
  ) { colors ->
    if (colors.isNotEmpty()) {
      val color1 = colors[0]
      val color2 = colors.getOrElse(1) { color1 }

      Box(
        modifier =
          Modifier.fillMaxSize().drawWithCache {
            val baseColor = Color(0xFF050505)
            val topGlow =
              Brush.radialGradient(
                colors = listOf(color1.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(size.width * 0.25f, size.height * 0.2f),
                radius = size.maxDimension * 0.85f,
              )
            val bottomGlow =
              Brush.radialGradient(
                colors = listOf(color2.copy(alpha = 0.50f), Color.Transparent),
                center = Offset(size.width * 0.8f, size.height * 0.78f),
                radius = size.maxDimension * 0.85f,
              )
            onDrawBehind {
              drawRect(color = baseColor)
              drawRect(brush = topGlow)
              drawRect(brush = bottomGlow)
            }
          },
      )
    } else {
      Box(modifier = Modifier.fillMaxSize().background(Color(0xFF050505)))
    }
  }
}
