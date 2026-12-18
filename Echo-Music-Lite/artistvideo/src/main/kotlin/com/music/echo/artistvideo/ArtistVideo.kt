package echo.music.iad1tya.artistvideo

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ArtistVideo(
  videoUrl: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  onReadyChange: (Boolean) -> Unit = {},
) = Unit
