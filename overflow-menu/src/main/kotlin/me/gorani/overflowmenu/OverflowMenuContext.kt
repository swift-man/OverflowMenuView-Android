package me.gorani.overflowmenu

import androidx.compose.foundation.layout.PaddingValues

/**
 * Presentation information and menu actions supplied to every content slot in
 * [OverflowMenuView].
 *
 * Slot content can use this context to react to drag progress or control the
 * menu without owning a coroutine scope.
 */
public class OverflowMenuContext internal constructor(
  /** Safe drawing insets reported by the current Compose window. */
  public val safeAreaInsets: PaddingValues,

  /** Whether any visible portion of the menu is currently presented. */
  public val isMenuPresented: Boolean,

  /** Normalized drawer progress from `0f` when closed to `1f` when open. */
  public val menuProgress: Float,

  private val openAction: () -> Unit,
  private val closeAction: () -> Unit,
  private val toggleAction: () -> Unit,
) {
  /** Opens the menu with the configured Material motion. */
  public fun openMenu(): Unit = openAction()

  /** Closes the menu with the configured Material motion. */
  public fun closeMenu(): Unit = closeAction()

  /** Opens a closed menu or closes an open menu. */
  public fun toggleMenu(): Unit = toggleAction()
}
