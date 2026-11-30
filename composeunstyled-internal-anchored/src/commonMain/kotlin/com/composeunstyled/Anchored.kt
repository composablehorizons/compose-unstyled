/*
 * Copyright (c) 2026 Composable Horizons
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package com.composeunstyled

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

data class FloatingPlacement(
  val position: IntOffset,
  val positionAdjustment: IntOffset,
  val side: AnchorSide = AnchorSide.Top,
)

fun calculateFloatingPlacement(
  density: Density,
  anchorBounds: IntRect,
  windowSize: IntSize,
  layoutDirection: LayoutDirection,
  contentSize: IntSize,
  side: AnchorSide,
  alignment: AnchorAlignment,
  sideOffset: Dp = 0.dp,
  alignmentOffset: Dp = 0.dp,
  collisionBehavior: CollisionBehavior = CollisionBehavior(
    side = CollisionStrategy.Shift,
    alignment = CollisionStrategy.Shift,
  ),
): FloatingPlacement {
  val sideOffsetPx = with(density) { sideOffset.roundToPx() }
  val alignmentOffsetPx = with(density) { alignmentOffset.roundToPx() }

  val resolvedSide = when (collisionBehavior.side) {
    CollisionStrategy.Flip -> chooseFlippedSide(
      side = side,
      anchorBounds = anchorBounds,
      windowSize = windowSize,
      layoutDirection = layoutDirection,
      contentSize = contentSize,
      sideOffsetPx = sideOffsetPx,
    )

    CollisionStrategy.Shift, CollisionStrategy.None -> side
  }

  val resolvedAlignment = when (collisionBehavior.alignment) {
    CollisionStrategy.Flip -> chooseFlippedAlignment(
      side = resolvedSide,
      alignment = alignment,
      anchorBounds = anchorBounds,
      windowSize = windowSize,
      layoutDirection = layoutDirection,
      contentSize = contentSize,
      alignmentOffsetPx = alignmentOffsetPx,
    )

    CollisionStrategy.Shift, CollisionStrategy.None -> alignment
  }

  val idealPosition = idealPosition(
    anchorBounds = anchorBounds,
    contentSize = contentSize,
    layoutDirection = layoutDirection,
    side = resolvedSide,
    alignment = resolvedAlignment,
    sideOffsetPx = sideOffsetPx,
    alignmentOffsetPx = alignmentOffsetPx,
  )
  val isVertical = resolvedSide == AnchorSide.Top || resolvedSide == AnchorSide.Bottom
  val clampSideAxis = collisionBehavior.side != CollisionStrategy.None
  val clampAlignmentAxis = collisionBehavior.alignment != CollisionStrategy.None
  val position = IntOffset(
    x = idealPosition.x.coerceInWindowAxis(
      windowSize.width,
      contentSize.width,
      if (isVertical) clampAlignmentAxis else clampSideAxis,
    ),
    y = idealPosition.y.coerceInWindowAxis(
      windowSize.height,
      contentSize.height,
      if (isVertical) clampSideAxis else clampAlignmentAxis,
    ),
  )
  return FloatingPlacement(
    position = position,
    positionAdjustment = position - idealPosition,
    side = resolvedSide,
  )
}

private fun idealPosition(
  anchorBounds: IntRect,
  contentSize: IntSize,
  layoutDirection: LayoutDirection,
  side: AnchorSide,
  alignment: AnchorAlignment,
  sideOffsetPx: Int,
  alignmentOffsetPx: Int,
): IntOffset {
  val x = when (side) {
    AnchorSide.Top, AnchorSide.Bottom -> when (alignment) {
      AnchorAlignment.Start -> if (layoutDirection == LayoutDirection.Ltr) {
        anchorBounds.left
      } else {
        anchorBounds.right - contentSize.width
      }

      AnchorAlignment.Center -> anchorBounds.left + anchorBounds.width / 2 - contentSize.width / 2
      AnchorAlignment.End -> if (layoutDirection == LayoutDirection.Ltr) {
        anchorBounds.right - contentSize.width
      } else {
        anchorBounds.left
      }
    }

    AnchorSide.Start -> if (layoutDirection == LayoutDirection.Ltr) {
      anchorBounds.left - contentSize.width
    } else {
      anchorBounds.right
    }

    AnchorSide.End -> if (layoutDirection == LayoutDirection.Ltr) {
      anchorBounds.right
    } else {
      anchorBounds.left - contentSize.width
    }
  }

  val y = when (side) {
    AnchorSide.Top -> anchorBounds.top - contentSize.height
    AnchorSide.Bottom -> anchorBounds.bottom
    AnchorSide.Start, AnchorSide.End -> when (alignment) {
      AnchorAlignment.Start -> anchorBounds.top
      AnchorAlignment.Center -> anchorBounds.top + anchorBounds.height / 2 - contentSize.height / 2
      AnchorAlignment.End -> anchorBounds.bottom - contentSize.height
    }
  }

  val isLtr = layoutDirection == LayoutDirection.Ltr
  val offsetX = when (side) {
    AnchorSide.Top, AnchorSide.Bottom -> alignmentOffsetPx * if (isLtr) 1 else -1
    AnchorSide.Start -> if (isLtr) -sideOffsetPx else sideOffsetPx
    AnchorSide.End -> if (isLtr) sideOffsetPx else -sideOffsetPx
  }
  val offsetY = when (side) {
    AnchorSide.Top -> -sideOffsetPx
    AnchorSide.Bottom -> sideOffsetPx
    AnchorSide.Start, AnchorSide.End -> alignmentOffsetPx
  }

  return IntOffset(
    x = x + offsetX,
    y = y + offsetY,
  )
}

private fun chooseFlippedSide(
  side: AnchorSide,
  anchorBounds: IntRect,
  windowSize: IntSize,
  layoutDirection: LayoutDirection,
  contentSize: IntSize,
  sideOffsetPx: Int,
): AnchorSide {
  val opposite = side.opposite()
  val required = side.requiredSpace(contentSize, sideOffsetPx)
  val sideSpace = availableSpace(side, anchorBounds, windowSize, layoutDirection)
  val oppositeSpace = availableSpace(opposite, anchorBounds, windowSize, layoutDirection)

  return when {
    sideSpace >= required -> side
    oppositeSpace >= required -> opposite
    sideSpace >= oppositeSpace -> side
    else -> opposite
  }
}

private fun AnchorSide.opposite(): AnchorSide = when (this) {
  AnchorSide.Top -> AnchorSide.Bottom
  AnchorSide.Bottom -> AnchorSide.Top
  AnchorSide.Start -> AnchorSide.End
  AnchorSide.End -> AnchorSide.Start
}

private fun chooseFlippedAlignment(
  side: AnchorSide,
  alignment: AnchorAlignment,
  anchorBounds: IntRect,
  windowSize: IntSize,
  layoutDirection: LayoutDirection,
  contentSize: IntSize,
  alignmentOffsetPx: Int,
): AnchorAlignment {
  if (alignment == AnchorAlignment.Center) {
    return alignment
  }
  val opposite = alignment.opposite()
  return when {
    alignmentFits(
      side = side,
      alignment = alignment,
      anchorBounds = anchorBounds,
      windowSize = windowSize,
      layoutDirection = layoutDirection,
      contentSize = contentSize,
      alignmentOffsetPx = alignmentOffsetPx,
    ) -> alignment

    alignmentFits(
      side = side,
      alignment = opposite,
      anchorBounds = anchorBounds,
      windowSize = windowSize,
      layoutDirection = layoutDirection,
      contentSize = contentSize,
      alignmentOffsetPx = alignmentOffsetPx,
    ) -> opposite

    else -> alignment
  }
}

private fun AnchorAlignment.opposite(): AnchorAlignment = when (this) {
  AnchorAlignment.Start -> AnchorAlignment.End
  AnchorAlignment.End -> AnchorAlignment.Start
  AnchorAlignment.Center -> AnchorAlignment.Center
}

private fun alignmentFits(
  side: AnchorSide,
  alignment: AnchorAlignment,
  anchorBounds: IntRect,
  windowSize: IntSize,
  layoutDirection: LayoutDirection,
  contentSize: IntSize,
  alignmentOffsetPx: Int,
): Boolean {
  val ideal = idealPosition(
    anchorBounds = anchorBounds,
    contentSize = contentSize,
    layoutDirection = layoutDirection,
    side = side,
    alignment = alignment,
    sideOffsetPx = 0,
    alignmentOffsetPx = alignmentOffsetPx,
  )
  return when (side) {
    AnchorSide.Top, AnchorSide.Bottom ->
      ideal.x.fitsInAxis(windowSize.width, contentSize.width)

    AnchorSide.Start, AnchorSide.End ->
      ideal.y.fitsInAxis(windowSize.height, contentSize.height)
  }
}

private fun Int.fitsInAxis(windowAxisSize: Int, contentAxisSize: Int): Boolean {
  val max = windowAxisSize - contentAxisSize
  return max >= 0 && this in 0..max
}

private fun AnchorSide.requiredSpace(contentSize: IntSize, sideOffsetPx: Int): Int =
  when (this) {
    AnchorSide.Top, AnchorSide.Bottom -> contentSize.height + sideOffsetPx
    AnchorSide.Start, AnchorSide.End -> contentSize.width + sideOffsetPx
  }

private fun availableSpace(
  side: AnchorSide,
  anchorBounds: IntRect,
  windowSize: IntSize,
  layoutDirection: LayoutDirection,
): Int = when (side) {
  AnchorSide.Top -> anchorBounds.top
  AnchorSide.Bottom -> windowSize.height - anchorBounds.bottom
  AnchorSide.Start -> if (layoutDirection == LayoutDirection.Ltr) {
    anchorBounds.left
  } else {
    windowSize.width - anchorBounds.right
  }

  AnchorSide.End -> if (layoutDirection == LayoutDirection.Ltr) {
    windowSize.width - anchorBounds.right
  } else {
    anchorBounds.left
  }
}

private fun Int.coerceInWindowAxis(windowSize: Int, contentSize: Int, clamp: Boolean): Int {
  if (clamp.not()) {
    return this
  }
  val max = windowSize - contentSize
  return if (max < 0) {
    0
  } else {
    coerceIn(0, max)
  }
}
