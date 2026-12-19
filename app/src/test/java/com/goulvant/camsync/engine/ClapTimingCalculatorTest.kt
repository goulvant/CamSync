package com.goulvant.camsync.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class ClapTimingCalculatorTest {

    @Test
    fun `matches SPEC table for 2 white frames across all FPS and screen Hz`() {
        // 30 fps
        assertEquals(4, ClapTimingCalculator.calculate(30, 60f).whiteFlashScreenFrames)
        assertEquals(6, ClapTimingCalculator.calculate(30, 90f).whiteFlashScreenFrames)
        assertEquals(8, ClapTimingCalculator.calculate(30, 120f).whiteFlashScreenFrames)

        // 60 fps
        assertEquals(2, ClapTimingCalculator.calculate(60, 60f).whiteFlashScreenFrames)
        assertEquals(3, ClapTimingCalculator.calculate(60, 90f).whiteFlashScreenFrames)
        assertEquals(4, ClapTimingCalculator.calculate(60, 120f).whiteFlashScreenFrames)

        // 100 fps (ceil rounding)
        assertEquals(2, ClapTimingCalculator.calculate(100, 60f).whiteFlashScreenFrames)
        assertEquals(2, ClapTimingCalculator.calculate(100, 90f).whiteFlashScreenFrames)
        assertEquals(3, ClapTimingCalculator.calculate(100, 120f).whiteFlashScreenFrames)

        // 120 fps
        assertEquals(1, ClapTimingCalculator.calculate(120, 60f).whiteFlashScreenFrames)
        assertEquals(2, ClapTimingCalculator.calculate(120, 90f).whiteFlashScreenFrames)
        assertEquals(2, ClapTimingCalculator.calculate(120, 120f).whiteFlashScreenFrames)
    }

    @Test
    fun `calculates 5 post-black frames properly`() {
        assertEquals(10, ClapTimingCalculator.calculate(60, 120f).postBlackScreenFrames)
        assertEquals(6, ClapTimingCalculator.calculate(100, 120f).postBlackScreenFrames)
        assertEquals(5, ClapTimingCalculator.calculate(120, 120f).postBlackScreenFrames)
    }

    @Test
    fun `chooses highest exact multiple refresh rate when available`() {
        val modes = listOf(60f, 90f, 120f)
        assertEquals(120f, ClapTimingCalculator.chooseBestRefreshRate(modes, 30), 0.01f)
        assertEquals(120f, ClapTimingCalculator.chooseBestRefreshRate(modes, 60), 0.01f)
        assertEquals(120f, ClapTimingCalculator.chooseBestRefreshRate(modes, 100), 0.01f)
        assertEquals(120f, ClapTimingCalculator.chooseBestRefreshRate(modes, 120), 0.01f)
    }
}
