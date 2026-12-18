package echo.music.iad1tya.artistvideo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object ArtistVideoCanvasProvider {
  suspend fun getBySongArtist(
    song: String,
    artist: String,
    album: String? = null,
    duration: Int? = null,
  ): ArtistVideoResponse? = null
}

@Serializable
data class ArtistVideoResponse(
  val name: String? = null,
  val artist: String? = null,
  @SerialName("static") val static: String? = null,
  @SerialName("animated") val animated: String? = null,
  @SerialName("videoUrl") val videoUrl: String? = null,
) {
  val preferredAnimationUrl: String?
    get() = animated?.takeIf { it.isNotBlank() } ?: videoUrl?.takeIf { it.isNotBlank() }
}
