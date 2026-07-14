package me.gorani.overflowmenu

import androidx.compose.foundation.layout.PaddingValues
import org.junit.Assert.assertEquals
import org.junit.Test

class OverflowMenuContextTest {
  @Test
  fun actionsDelegateToTheirConfiguredBoundaries() {
    val actions = mutableListOf<String>()
    val context = OverflowMenuContext(
      safeAreaInsets = PaddingValues(),
      isMenuPresented = true,
      menuProgress = 0.75f,
      openAction = { actions += "open" },
      closeAction = { actions += "close" },
      toggleAction = { actions += "toggle" },
    )

    context.openMenu()
    context.closeMenu()
    context.toggleMenu()

    assertEquals(listOf("open", "close", "toggle"), actions)
    assertEquals(true, context.isMenuPresented)
    assertEquals(0.75f, context.menuProgress)
  }
}
