package echo.music.iad1tya.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import echo.music.iad1tya.ui.theme.isNothingTheme

@Composable
fun OnlineBlur(
  thumbnailUrl: String?,
  modifier: Modifier = Modifier,
) {
  if (MaterialTheme.isNothingTheme) return
  val context = LocalContext.current
  val surfaceColor = MaterialTheme.colorScheme.surface

  val tinyRequest =
    remember(thumbnailUrl, context) {
      thumbnailUrl?.let {
        ImageRequest.Builder(context)
          .data(it)
          .size(24, 24)
          .crossfade(false)
          .build()
      }
    }

  Box(modifier = modifier) {
    if (tinyRequest != null) {
      AsyncImage(
        model = tinyRequest,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  surfaceColor.copy(alpha = 0.30f),
                  surfaceColor.copy(alpha = 0.75f),
                  surfaceColor,
                ),
            ),
          ),
    )
  }
}
