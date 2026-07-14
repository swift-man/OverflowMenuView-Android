package me.gorani.overflowmenu

import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember

/** The stable presentation values supported by [OverflowMenuState]. */
public enum class OverflowMenuValue {
  /** The drawer is fully closed. */
  Closed,

  /** The drawer is fully open. */
  Open,
}

/**
 * Hoistable state for [OverflowMenuView].
 *
 * Use [open], [close], or [toggle] from a coroutine when a parent needs to
 * control the menu. Slot content can use the non-suspending actions on
 * [OverflowMenuContext].
 */
@Stable
public class OverflowMenuState internal constructor(
  internal val drawerState: DrawerState,
) {
  private var drawerWidthPx: Float = Float.NaN

  /** The value at which the latest transition completed. */
  public val currentValue: OverflowMenuValue
    get() = drawerState.currentValue.toOverflowMenuValue()

  /** The value toward which the drawer is moving. */
  public val targetValue: OverflowMenuValue
    get() = drawerState.targetValue.toOverflowMenuValue()

  /** Normalized drawer progress from `0f` when closed to `1f` when open. */
  @OptIn(ExperimentalMaterial3Api::class)
  public val menuProgress: Float
    get() = calculateMenuProgress(
      currentOffset = drawerState.currentOffset,
      drawerWidth = drawerWidthPx,
      fallbackValue = currentValue,
    )

  /** Whether any visible portion of the menu is currently presented. */
  public val isMenuPresented: Boolean
    get() = menuProgress > VisibleProgressThreshold

  /** Opens the menu and suspends until the transition completes or is cancelled. */
  public suspend fun open(): Unit = drawerState.open()

  /** Closes the menu and suspends until the transition completes or is cancelled. */
  public suspend fun close(): Unit = drawerState.close()

  /** Toggles the menu and suspends until the transition completes or is cancelled. */
  public suspend fun toggle() {
    if (targetValue == OverflowMenuValue.Open) {
      close()
    } else {
      open()
    }
  }

  internal suspend fun snapTo(value: OverflowMenuValue): Unit =
    drawerState.snapTo(value.toDrawerValue())

  internal fun updateDrawerWidth(drawerWidthPx: Float) {
    this.drawerWidthPx = drawerWidthPx
  }

  private companion object {
    const val VisibleProgressThreshold: Float = 0.001f
  }
}

/**
 * Creates and remembers an [OverflowMenuState] across recompositions and
 * configuration changes.
 *
 * @param initialValue presentation value used before restored state is available.
 */
@Composable
public fun rememberOverflowMenuState(
  initialValue: OverflowMenuValue = OverflowMenuValue.Closed,
): OverflowMenuState {
  val drawerState = rememberDrawerState(initialValue = initialValue.toDrawerValue())
  return remember(drawerState) { OverflowMenuState(drawerState) }
}

internal fun DrawerValue.toOverflowMenuValue(): OverflowMenuValue = when (this) {
  DrawerValue.Open -> OverflowMenuValue.Open
  DrawerValue.Closed -> OverflowMenuValue.Closed
}

internal fun OverflowMenuValue.toDrawerValue(): DrawerValue = when (this) {
  OverflowMenuValue.Open -> DrawerValue.Open
  OverflowMenuValue.Closed -> DrawerValue.Closed
}

internal fun calculateMenuProgress(
  currentOffset: Float,
  drawerWidth: Float,
  fallbackValue: OverflowMenuValue,
): Float {
  if (!currentOffset.isFinite() || !drawerWidth.isFinite() || drawerWidth <= 0f) {
    return if (fallbackValue == OverflowMenuValue.Open) 1f else 0f
  }

  return ((currentOffset + drawerWidth) / drawerWidth).coerceIn(0f, 1f)
}
