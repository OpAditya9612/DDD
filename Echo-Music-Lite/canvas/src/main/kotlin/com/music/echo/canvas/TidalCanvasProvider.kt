package echo.music.iad1tya.canvas

object TidalCanvasProvider {
  suspend fun getBySongArtist(song: String, artist: String, album: String? = null): CanvasArtwork? = null

  suspend fun getByAlbumArtist(album: String, artist: String): CanvasArtwork? = null
}
