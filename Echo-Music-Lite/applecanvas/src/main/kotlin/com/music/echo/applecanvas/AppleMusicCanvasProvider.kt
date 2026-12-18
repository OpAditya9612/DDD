package echo.music.iad1tya.applecanvas

import echo.music.iad1tya.canvas.CanvasArtwork

object AppleMusicCanvasProvider {
  suspend fun getByAlbumArtist(
    album: String,
    artist: String,
    storefront: String = "us",
  ): CanvasArtwork? = null

  suspend fun getBySongArtist(
    song: String,
    artist: String,
    album: String? = null,
    storefront: String = "us",
  ): CanvasArtwork? = null

  suspend fun getByAlbumId(
    albumId: String,
    storefront: String = "us",
  ): CanvasArtwork? = null
}
