/** vivimusic Project (C) 2026 Licensed under GPL-3.0 | See git history for contributors */
package echo.music.iad1tya.ui.component

import android.os.Build
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import echo.music.iad1tya.ui.component.backdrop.Backdrop

@Stable
data class GlassEffectConfig(
  val globalEnabled: Boolean = false,
  val vibrancy: Float = 1f,
  val blurRadius: Float = 8f,
  val lensHeight: Float = 0.5f,
  val lensAmount: Float = 0.5f,
  val chromaticAberration: Boolean = false,
  val depthEffect: Boolean = false,
  val surfaceTintColor: Color = Color.Unspecified,
  val surfaceOpacity: Float = 0.4f,
  val textColor: Color = Color.Unspecified,
  val playerEnabled: Boolean = false,
  val miniPlayerEnabled: Boolean = false,
  val navBarEnabled: Boolean = false,
) {
  fun isEnabledFor(component: GlassComponent): Boolean = false
}

enum class GlassComponent {
  PLAYER,
  MINI_PLAYER,
  NAV_BAR,
}

internal const val LENS_MAX_DP = 48f
internal const val PLAYER_BLUR_MULTIPLIER = 4f
internal const val MIN_GLASS_RESOLUTION_SCALE = 0.33f
internal const val MAX_GLASS_RESOLUTION_SCALE = 0.5f
internal const val FULL_QUALITY_BLUR_DP = 8f

fun glassResolutionScale(blurRadiusDp: Float): Float = MIN_GLASS_RESOLUTION_SCALE

fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = false

fun glassSaturation(vibrancy: Float): Float = 1f + 0.5f * vibrancy.coerceIn(0f, 2f)

val LocalGlassEffectConfig = staticCompositionLocalOf { GlassEffectConfig() }

val LocalAppBackdrop = staticCompositionLocalOf<Backdrop> { error("No AppBackdrop provided") }

@Composable
fun Modifier.liquidGlass(
  config: GlassEffectConfig,
  shape: CornerBasedShape = RoundedCornerShape(0.dp),
  applyEdgeEffects: Boolean = true,
  blurRadiusDp: Float = config.blurRadius,
): Modifier = this
