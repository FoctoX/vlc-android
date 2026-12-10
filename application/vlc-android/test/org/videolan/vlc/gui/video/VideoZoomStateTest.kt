package org.videolan.vlc.gui.video

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class VideoZoomStateTest {

    @Test
    fun zoomInAndOutClampsToBounds() {
        val state = VideoZoomState(minScale = 1f, maxScale = 5f)
        assertFalse(state.isZoomed)

        val zoomed = state.zoomBy(
            scaleFactor = 2f,
            focusX = 500f,
            focusY = 500f,
            prevFocusX = 500f,
            prevFocusY = 500f,
            targetLeft = 0f,
            targetTop = 0f,
            targetRight = 1000f,
            targetBottom = 1000f,
            containerWidth = 1000f,
            containerHeight = 1000f
        )
        assertTrue(zoomed)
        assertTrue(state.isZoomed)
        assertEquals(2f, state.scale, 0.001f)
        assertEquals(0f, state.translationX, 0.001f)
        assertEquals(0f, state.translationY, 0.001f)

        state.zoomBy(
            scaleFactor = 10f,
            focusX = 500f,
            focusY = 500f,
            prevFocusX = 500f,
            prevFocusY = 500f,
            targetLeft = 0f,
            targetTop = 0f,
            targetRight = 1000f,
            targetBottom = 1000f,
            containerWidth = 1000f,
            containerHeight = 1000f
        )
        assertEquals(5f, state.scale, 0.001f)

        state.zoomBy(
            scaleFactor = 0.1f,
            focusX = 500f,
            focusY = 500f,
            prevFocusX = 500f,
            prevFocusY = 500f,
            targetLeft = 0f,
            targetTop = 0f,
            targetRight = 1000f,
            targetBottom = 1000f,
            containerWidth = 1000f,
            containerHeight = 1000f
        )
        assertFalse(state.isZoomed)
        assertEquals(1f, state.scale, 0.001f)
        assertEquals(0f, state.translationX, 0.001f)
        assertEquals(0f, state.translationY, 0.001f)
    }

    @Test
    fun zoomAroundFocalPointKeepsFocusStationary() {
        val state = VideoZoomState(minScale = 1f, maxScale = 5f)
        state.zoomBy(
            scaleFactor = 2f,
            focusX = 700f,
            focusY = 500f,
            prevFocusX = 700f,
            prevFocusY = 500f,
            targetLeft = 0f,
            targetTop = 0f,
            targetRight = 1000f,
            targetBottom = 1000f,
            containerWidth = 1000f,
            containerHeight = 1000f
        )
        assertEquals(2f, state.scale, 0.001f)
        assertEquals(-200f, state.translationX, 0.001f)
        assertEquals(0f, state.translationY, 0.001f)
    }

    @Test
    fun panOnlyMovesWhileZoomedAndRespectsLetterboxedBounds() {
        val state = VideoZoomState(minScale = 1f, maxScale = 5f)

        // Panning at 1x should do nothing
        state.panBy(100f, 100f, 200f, 0f, 1200f, 1000f, 1400f, 1000f)
        assertEquals(0f, state.translationX, 0.001f)
        assertEquals(0f, state.translationY, 0.001f)

        // Target is 1000x1000 centered inside 1400x1000 (200px letterbox on each side).
        // At 1.2x, scaled width is 1200 <= 1400 (no horizontal overflow), scaled height is 1200 > 1000 (100px vertical overflow each side).
        state.zoomBy(
            scaleFactor = 1.2f,
            focusX = 700f,
            focusY = 500f,
            prevFocusX = 700f,
            prevFocusY = 500f,
            targetLeft = 200f,
            targetTop = 0f,
            targetRight = 1200f,
            targetBottom = 1000f,
            containerWidth = 1400f,
            containerHeight = 1000f
        )
        state.panBy(500f, 500f, 200f, 0f, 1200f, 1000f, 1400f, 1000f)
        assertEquals(0f, state.translationX, 0.001f)
        assertEquals(100f, state.translationY, 0.001f)

        // At 2x, scaled width is 2000 > 1400 (300px horizontal overflow each side).
        state.zoomBy(
            scaleFactor = 2f / 1.2f,
            focusX = 700f,
            focusY = 500f,
            prevFocusX = 700f,
            prevFocusY = 500f,
            targetLeft = 200f,
            targetTop = 0f,
            targetRight = 1200f,
            targetBottom = 1000f,
            containerWidth = 1400f,
            containerHeight = 1000f
        )
        state.panBy(-1000f, -1000f, 200f, 0f, 1200f, 1000f, 1400f, 1000f)
        assertEquals(-300f, state.translationX, 0.001f)
        assertEquals(-500f, state.translationY, 0.001f)
    }

    @Test
    fun snapToMinIfCloseResetsSmallZoom() {
        val state = VideoZoomState(minScale = 1f, maxScale = 5f)
        state.zoomBy(
            scaleFactor = 1.02f,
            focusX = 600f,
            focusY = 600f,
            prevFocusX = 600f,
            prevFocusY = 600f,
            targetLeft = 0f,
            targetTop = 0f,
            targetRight = 1000f,
            targetBottom = 1000f,
            containerWidth = 1000f,
            containerHeight = 1000f
        )
        assertTrue(state.snapToMinIfClose(threshold = 1.03f))
        assertFalse(state.isZoomed)
        assertEquals(1f, state.scale, 0.001f)
        assertEquals(0f, state.translationX, 0.001f)
        assertEquals(0f, state.translationY, 0.001f)
    }
}
