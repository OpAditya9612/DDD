package echo.music.iad1tya.ui.component.backdrop.backdrops

import androidx.compose.ui.Modifier

/** Lite build no-op: avoids double-rendering the entire UI into an offscreen GPU layer every frame. */
fun Modifier.layerBackdrop(backdrop: LayerBackdrop): Modifier = this
