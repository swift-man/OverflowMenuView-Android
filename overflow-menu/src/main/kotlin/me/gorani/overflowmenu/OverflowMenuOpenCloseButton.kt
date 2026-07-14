package me.gorani.overflowmenu

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Default hamburger button used by [OverflowMenuView].
 *
 * The button inherits Material content colors instead of forcing a light or
 * dark appearance.
 */
@Composable
public fun OverflowMenuOpenCloseButton(
  isMenuPresented: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
) {
  IconButton(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    colors = colors,
  ) {
    Icon(
      imageVector = Icons.Default.Menu,
      contentDescription = if (isMenuPresented) "Close menu" else "Open menu",
    )
  }
}
