package me.gorani.overflowmenu

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OverflowMenuViewTest {
  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun defaultButtonOpensAndClosesWithOrderedEvents() {
    lateinit var menuState: OverflowMenuState
    val events = mutableListOf<OverflowMenuEvent>()

    composeRule.setContent {
      MaterialTheme {
        val state = rememberOverflowMenuState()
        SideEffect { menuState = state }

        OverflowMenuView(
          state = state,
          onEvent = events::add,
          drawerContent = { Text("Drawer") },
          mainContent = { Text("Main") },
        )
      }
    }

    composeRule.onNodeWithContentDescription("Open menu").performClick()
    composeRule.waitUntil { menuState.currentValue == OverflowMenuValue.Open }
    composeRule.onNodeWithContentDescription("Close menu").performClick()
    composeRule.waitUntil { menuState.currentValue == OverflowMenuValue.Closed }

    composeRule.runOnIdle {
      assertEquals(
        listOf(
          OverflowMenuEvent.WillOpen,
          OverflowMenuEvent.DidOpen,
          OverflowMenuEvent.WillClose,
          OverflowMenuEvent.DidClose,
        ),
        events,
      )
    }
  }

  @Test
  fun disabledInteractionKeepsTheMenuClosed() {
    lateinit var menuState: OverflowMenuState

    composeRule.setContent {
      MaterialTheme {
        val state = rememberOverflowMenuState()
        SideEffect { menuState = state }

        OverflowMenuView(
          state = state,
          isMenuInteractionEnabled = false,
          drawerContent = { Text("Drawer") },
          mainContent = { context ->
            Button(onClick = context::openMenu) {
              Text("Open from content")
            }
          },
        )
      }
    }

    composeRule.onNodeWithContentDescription("Open menu").assertIsNotEnabled()
    composeRule.onNodeWithText("Open from content").performClick()
    composeRule.waitForIdle()

    composeRule.runOnIdle {
      assertEquals(OverflowMenuValue.Closed, menuState.currentValue)
    }
  }

  @Test
  fun systemBackClosesAnOpenMenu() {
    lateinit var menuState: OverflowMenuState
    lateinit var backDispatcher: OnBackPressedDispatcher

    composeRule.setContent {
      MaterialTheme {
        val state = rememberOverflowMenuState(initialValue = OverflowMenuValue.Open)
        val dispatcher = checkNotNull(LocalOnBackPressedDispatcherOwner.current)
          .onBackPressedDispatcher
        SideEffect {
          menuState = state
          backDispatcher = dispatcher
        }

        OverflowMenuView(
          state = state,
          drawerContent = { Text("Drawer") },
          mainContent = { Text("Main") },
        )
      }
    }

    composeRule.waitUntil { menuState.currentValue == OverflowMenuValue.Open }
    composeRule.runOnIdle { backDispatcher.onBackPressed() }
    composeRule.waitUntil { menuState.currentValue == OverflowMenuValue.Closed }
  }
}
