package me.gorani.overflowmenu

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Colors used by the built-in top-bar surface. */
@Immutable
public data class OverflowMenuTopBarColors(
  /** Adaptive container color for the top bar. */
  public val containerColor: Color,

  /** Content color inherited by top-bar slots and the default menu button. */
  public val contentColor: Color,

  /** Color of the one-pixel top-bar outline. */
  public val borderColor: Color,
)

/** Defaults used by [OverflowMenuView] and [OverflowMenuOpenCloseButton]. */
public object OverflowMenuDefaults {
  /** Default drawer width, matching the Apple package. */
  public val DrawerWidth = 304.dp

  /** Default maximum dim opacity behind an open drawer. */
  public const val MaxDimOpacity: Float = 0.12f

  /**
   * Creates top-bar colors from the current [MaterialTheme].
   *
   * No fixed light or dark color is used by default, so the top bar and menu
   * button follow the application's active Material color scheme.
   */
  @Composable
  public fun topBarColors(
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(containerColor),
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
  ): OverflowMenuTopBarColors = OverflowMenuTopBarColors(
    containerColor = containerColor,
    contentColor = contentColor,
    borderColor = borderColor,
  )
}
