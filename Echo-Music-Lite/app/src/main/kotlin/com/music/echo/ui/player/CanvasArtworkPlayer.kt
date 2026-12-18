package echo.music.iad1tya.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun CanvasArtworkPlayer(
  primaryUrl: String?,
  fallbackUrl: String?,
  isPlaying: Boolean,
  clipStartMs: Long? = null,
  clipEndMs: Long? = null,
  modifier: Modifier = Modifier,
) = Unit
