package me.gorani.overflowmenu

import org.junit.Assert.assertEquals
import org.junit.Test

class OverflowMenuProgressTest {
  @Test
  fun offsetIsNormalizedAcrossTheDrawerWidth() {
    assertEquals(0f, calculateMenuProgress(-304f, 304f, OverflowMenuValue.Open))
    assertEquals(0.5f, calculateMenuProgress(-152f, 304f, OverflowMenuValue.Closed))
    assertEquals(1f, calculateMenuProgress(0f, 304f, OverflowMenuValue.Closed))
  }

  @Test
  fun progressIsClampedToItsPublicRange() {
    assertEquals(0f, calculateMenuProgress(-400f, 304f, OverflowMenuValue.Open))
    assertEquals(1f, calculateMenuProgress(40f, 304f, OverflowMenuValue.Closed))
  }

  @Test
  fun unavailableLayoutUsesTheSettledValue() {
    assertEquals(
      0f,
      calculateMenuProgress(Float.NaN, Float.NaN, OverflowMenuValue.Closed),
    )
    assertEquals(
      1f,
      calculateMenuProgress(Float.NaN, 304f, OverflowMenuValue.Open),
    )
  }
}
