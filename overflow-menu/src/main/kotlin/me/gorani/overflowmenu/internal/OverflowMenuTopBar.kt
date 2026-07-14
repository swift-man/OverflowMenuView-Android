package me.gorani.overflowmenu.internal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.gorani.overflowmenu.OverflowMenuContext
import me.gorani.overflowmenu.OverflowMenuTopBarColors

@Composable
internal fun OverflowMenuTopBar(
  context: OverflowMenuContext,
  colors: OverflowMenuTopBarColors,
  title: @Composable (OverflowMenuContext) -> Unit,
  leadingContent: @Composable (OverflowMenuContext) -> Unit,
  trailingContent: @Composable (OverflowMenuContext) -> Unit,
  openCloseButton: @Composable (OverflowMenuContext) -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = colors.containerColor,
    contentColor = colors.contentColor,
    border = BorderStroke(1.dp, colors.borderColor),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        openCloseButton(context)
        leadingContent(context)
      }

      Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.Center,
      ) {
        title(context)
      }

      Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.CenterEnd,
      ) {
        trailingContent(context)
      }
    }
  }
}
