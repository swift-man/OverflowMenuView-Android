package me.gorani.overflowmenu.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.gorani.overflowmenu.OverflowMenuView
import me.gorani.overflowmenu.rememberOverflowMenuState

@Composable
internal fun OverflowMenuSample() {
  val menuState = rememberOverflowMenuState()

  OverflowMenuView(
    state = menuState,
    title = {
      Text(
        text = "Inbox",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
      )
    },
    trailingContent = { context ->
      Text(
        text = "${(context.menuProgress * 100).toInt()}%",
        style = MaterialTheme.typography.labelMedium,
      )
    },
    drawerContent = { context ->
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "Menu",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.SemiBold,
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        listOf("Inbox", "Saved", "Archive", "Settings").forEach { item ->
          TextButton(
            onClick = context::closeMenu,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(item, modifier = Modifier.fillMaxWidth())
          }
        }
      }
    },
    mainContent = { context ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Text(
          text = "OverflowMenuUI for Android",
          style = MaterialTheme.typography.headlineMedium,
        )
        Text(
          text = "Swipe horizontally or use the menu button.",
          style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = context::openMenu) {
          Text("Open menu")
        }
      }
    },
  )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun OverflowMenuSamplePreview() {
  MaterialTheme {
    OverflowMenuSample()
  }
}
