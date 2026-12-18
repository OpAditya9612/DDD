package echo.music.iad1tya.playback.audio

import java.io.Closeable

/** Where a stretch of audio has a voice (singing, rap), as ms ranges from its start. */
fun interface VocalDetector {
  fun vocals(pcm: MonoPcm): List<LongRange>
}

/** Lite stub: skips loading Silero VAD ONNX neural model on low-end devices. */
class SileroVocalDetector(model: ByteArray) : VocalDetector, Closeable {
  override fun vocals(pcm: MonoPcm): List<LongRange> = emptyList()

  override fun close() = Unit
}
