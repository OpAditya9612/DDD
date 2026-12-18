package echo.music.iad1tya.canvas

object YouTubeVideoCanvasProvider {
  suspend fun getCanvasForVideo(
    videoId: String,
    title: String? = null,
    artist: String? = null,
    durationSec: Long? = null,
  ): CanvasArtwork? = null
}
