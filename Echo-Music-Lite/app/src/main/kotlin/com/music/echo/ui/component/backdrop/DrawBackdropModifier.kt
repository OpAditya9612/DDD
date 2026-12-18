package echo.music.iad1tya.ui.component.backdrop

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import echo.music.iad1tya.ui.component.backdrop.backdrops.LayerBackdrop
import echo.music.iad1tya.ui.component.backdrop.highlight.Highlight
import echo.music.iad1tya.ui.component.backdrop.shadow.InnerShadow
import echo.music.iad1tya.ui.component.backdrop.shadow.Shadow

private val DefaultHighlight = { Highlight.Default }
private val DefaultShadow = { Shadow.Default }
private val DefaultOnDrawBackdrop: DrawScope.(DrawScope.() -> Unit) -> Unit = { it() }

fun Modifier.drawPlainBackdrop(
  backdrop: Backdrop,
  shape: () -> Shape,
  effects: BackdropEffectScope.() -> Unit,
  layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
  exportedBackdrop: LayerBackdrop? = null,
  onDrawBehind: (DrawScope.() -> Unit)? = null,
  onDrawBackdrop: DrawScope.(drawBackdrop: DrawScope.() -> Unit) -> Unit = DefaultOnDrawBackdrop,
  onDrawSurface: (DrawScope.() -> Unit)? = null,
  onDrawFront: (DrawScope.() -> Unit)? = null,
): Modifier {
  return this.graphicsLayer {
      this.shape = shape()
      clip = true
      layerBlock?.invoke(this)
    }
    .drawWithContent {
      onDrawBehind?.invoke(this)
      onDrawSurface?.invoke(this)
      drawContent()
      onDrawFront?.invoke(this)
    }
}

fun Modifier.drawBackdrop(
  backdrop: Backdrop,
  shape: () -> Shape,
  effects: BackdropEffectScope.() -> Unit,
  highlight: (() -> Highlight?)? = DefaultHighlight,
  shadow: (() -> Shadow?)? = DefaultShadow,
  innerShadow: (() -> InnerShadow?)? = null,
  layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
  exportedBackdrop: LayerBackdrop? = null,
  onDrawBehind: (DrawScope.() -> Unit)? = null,
  onDrawBackdrop: DrawScope.(drawBackdrop: DrawScope.() -> Unit) -> Unit = DefaultOnDrawBackdrop,
  onDrawSurface: (DrawScope.() -> Unit)? = null,
  onDrawFront: (DrawScope.() -> Unit)? = null,
  backdropScale: Float = 1f,
): Modifier {
  return this.graphicsLayer {
      this.shape = shape()
      clip = true
      layerBlock?.invoke(this)
    }
    .drawWithContent {
      onDrawBehind?.invoke(this)
      onDrawSurface?.invoke(this)
      drawContent()
      onDrawFront?.invoke(this)
    }
}
