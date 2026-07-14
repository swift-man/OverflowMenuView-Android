package me.gorani.overflowmenu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.launch
import me.gorani.overflowmenu.internal.OverflowMenuTopBar

/**
 * A state-driven Jetpack Compose container with a start-side overflow menu,
 * main content surface, dim overlay, and customizable top bar.
 *
 * The drawer uses Material 3 navigation drawer gestures and motion. Every
 * content slot receives an [OverflowMenuContext] so it can observe progress or
 * control the menu without reaching into internal state.
 *
 * @param drawerContent content displayed inside the start-side drawer.
 * @param mainContent primary screen content displayed below the top bar.
 * @param modifier modifier applied to the complete menu container.
 * @param state hoistable state used for external menu control.
 * @param drawerWidth fixed width of the drawer; values below `1.dp` are clamped.
 * @param maxDimOpacity maximum opacity of the overlay above main content.
 * @param verticalSpacing spacing between the top bar and main content.
 * @param mainPadding padding inside safe drawing insets around main content.
 * @param sidePadding padding inside safe drawing insets around drawer content.
 * @param topBarColors adaptive Material colors used by the top bar.
 * @param isMenuInteractionEnabled whether gestures and menu actions may open the drawer.
 * @param onEvent receives presentation lifecycle changes.
 * @param title centered top-bar content.
 * @param leadingContent content beside the menu button on the start side.
 * @param trailingContent content aligned to the end side of the top bar.
 * @param openCloseButton customizable menu control; defaults to a Material hamburger button.
 * @param drawerBackground background drawn behind drawer content and system insets.
 * @param mainBackground background drawn behind the main panel and system insets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun OverflowMenuView(
  drawerContent: @Composable (OverflowMenuContext) -> Unit,
  mainContent: @Composable (OverflowMenuContext) -> Unit,
  modifier: Modifier = Modifier,
  state: OverflowMenuState = rememberOverflowMenuState(),
  drawerWidth: Dp = OverflowMenuDefaults.DrawerWidth,
  maxDimOpacity: Float = OverflowMenuDefaults.MaxDimOpacity,
  verticalSpacing: Dp = 18.dp,
  mainPadding: PaddingValues = PaddingValues(16.dp),
  sidePadding: PaddingValues = PaddingValues(20.dp),
  topBarColors: OverflowMenuTopBarColors = OverflowMenuDefaults.topBarColors(),
  isMenuInteractionEnabled: Boolean = true,
  onEvent: (OverflowMenuEvent) -> Unit = {},
  title: @Composable (OverflowMenuContext) -> Unit = {},
  leadingContent: @Composable (OverflowMenuContext) -> Unit = {},
  trailingContent: @Composable (OverflowMenuContext) -> Unit = {},
  openCloseButton: @Composable (OverflowMenuContext) -> Unit = { context ->
    OverflowMenuOpenCloseButton(
      isMenuPresented = context.isMenuPresented,
      onClick = context::toggleMenu,
      enabled = isMenuInteractionEnabled,
    )
  },
  drawerBackground: @Composable BoxScope.() -> Unit = {
    Box(
      Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surfaceContainerLow),
    )
  },
  mainBackground: @Composable BoxScope.() -> Unit = {
    Box(
      Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surface),
    )
  },
) {
  val resolvedDrawerWidth = drawerWidth.coerceAtLeast(1.dp)
  val resolvedMaxDimOpacity = maxDimOpacity.coerceIn(0f, 1f)
  val safeAreaInsets = WindowInsets.safeDrawing.asPaddingValues()
  val coroutineScope = rememberCoroutineScope()
  val latestOnEvent by rememberUpdatedState(onEvent)
  val density = LocalDensity.current

  SideEffect {
    with(density) {
      state.updateDrawerWidth(resolvedDrawerWidth.toPx())
    }
  }

  LaunchedEffect(state, isMenuInteractionEnabled, state.targetValue) {
    if (!isMenuInteractionEnabled && state.targetValue != OverflowMenuValue.Closed) {
      state.close()
    }
  }

  LaunchedEffect(state) {
    var previousTarget = state.targetValue
    var previousCurrent = state.currentValue
    var announcedTarget = previousTarget

    snapshotFlow { state.targetValue to state.currentValue }
      .collect { (target, current) ->
        if (target != previousTarget) {
          latestOnEvent(target.willEvent)
          announcedTarget = target
          previousTarget = target
        }

        if (current != previousCurrent) {
          if (announcedTarget != current) {
            latestOnEvent(current.willEvent)
            announcedTarget = current
          }
          latestOnEvent(current.didEvent)
          previousCurrent = current
        }
      }
  }

  LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
    coroutineScope.launch {
      state.snapTo(OverflowMenuValue.Closed)
    }
  }

  val context = OverflowMenuContext(
    safeAreaInsets = safeAreaInsets,
    isMenuPresented = state.isMenuPresented,
    menuProgress = state.menuProgress,
    openAction = {
      if (isMenuInteractionEnabled) {
        coroutineScope.launch { state.open() }
      }
    },
    closeAction = {
      coroutineScope.launch { state.close() }
    },
    toggleAction = {
      coroutineScope.launch {
        if (isMenuInteractionEnabled) {
          state.toggle()
        } else {
          state.close()
        }
      }
    },
  )

  BackHandler(enabled = context.isMenuPresented) {
    context.closeMenu()
  }

  DismissibleNavigationDrawer(
    drawerContent = {
      Box(
        modifier = Modifier
          .width(resolvedDrawerWidth)
          .fillMaxHeight(),
      ) {
        drawerBackground()

        Box(
          modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(sidePadding),
          contentAlignment = Alignment.TopStart,
        ) {
          drawerContent(context)
        }
      }
    },
    modifier = modifier.fillMaxSize(),
    drawerState = state.drawerState,
    gesturesEnabled = isMenuInteractionEnabled,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      mainBackground()

      Column(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(mainPadding),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
      ) {
        OverflowMenuTopBar(
          context = context,
          colors = topBarColors,
          title = title,
          leadingContent = leadingContent,
          trailingContent = trailingContent,
          openCloseButton = openCloseButton,
        )

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          contentAlignment = Alignment.TopStart,
        ) {
          mainContent(context)
        }
      }

      if (context.menuProgress > 0.001f) {
        val interactionSource = remember { MutableInteractionSource() }
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Color.Black.copy(alpha = resolvedMaxDimOpacity * context.menuProgress),
            )
            .clickable(
              interactionSource = interactionSource,
              indication = null,
              onClickLabel = "Close menu",
              role = Role.Button,
              onClick = context::closeMenu,
            ),
        )
      }
    }
  }
}
