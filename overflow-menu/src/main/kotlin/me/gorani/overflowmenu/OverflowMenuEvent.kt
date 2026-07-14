package me.gorani.overflowmenu

/** Lifecycle events emitted while an overflow menu changes presentation state. */
public enum class OverflowMenuEvent {
  /** Emitted when the menu starts opening. */
  WillOpen,

  /** Emitted when the menu has fully opened. */
  DidOpen,

  /** Emitted when the menu starts closing. */
  WillClose,

  /** Emitted when the menu has fully closed. */
  DidClose,
}

internal val OverflowMenuValue.willEvent: OverflowMenuEvent
  get() = when (this) {
    OverflowMenuValue.Open -> OverflowMenuEvent.WillOpen
    OverflowMenuValue.Closed -> OverflowMenuEvent.WillClose
  }

internal val OverflowMenuValue.didEvent: OverflowMenuEvent
  get() = when (this) {
    OverflowMenuValue.Open -> OverflowMenuEvent.DidOpen
    OverflowMenuValue.Closed -> OverflowMenuEvent.DidClose
  }
