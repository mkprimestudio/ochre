package app.ochre

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageOpsTest {

    private fun frame(w: Int, h: Int, color: Int = 0xFF3366CC.toInt()) =
        ImageOps.Frame(IntArray(w * h) { color }, w, h)

    @Test
    fun rotateSwapsDimensions() {
        val out = ImageOps.rotateClockwise(frame(4, 2))
        assertEquals(2, out.width)
        assertEquals(4, out.height)
        assertEquals(8, out.pixels.size)
    }

    @Test
    fun rotateMovesTopLeftToTopRight() {
        val f = frame(2, 2, 0xFF000000.toInt())
        f.pixels[0] = 0xFFFF0000.toInt()
        val out = ImageOps.rotateClockwise(f)
        assertEquals(0xFFFF0000.toInt(), out.pixels[1])
    }

    @Test
    fun flipIsItsOwnInverse() {
        val f = frame(3, 1)
        f.pixels[0] = 0xFF00FF00.toInt()
        val once = ImageOps.flipHorizontal(f)
        assertEquals(0xFF00FF00.toInt(), once.pixels[2])
        assertEquals(0xFF00FF00.toInt(), ImageOps.flipHorizontal(once).pixels[0])
    }

    @Test
    fun zeroAdjustChangesNothing() {
        val f = frame(5, 5, 0xFF123456.toInt())
        val out = ImageOps.adjust(f, 0, 0, 0)
        assertEquals(0xFF123456.toInt(), out.pixels[0])
    }

    @Test
    fun brightnessLiftsChannels() {
        val f = frame(2, 2, 0xFF404040.toInt())
        val out = ImageOps.adjust(f, 20, 0, 0)
        val r = (out.pixels[0] shr 16) and 0xFF
        assertTrue("expected brighter than 64 but was $r", r > 64)
    }

    @Test
    fun monoFilterGivesEqualChannels() {
        val f = frame(4, 4, 0xFFAA3311.toInt())
        val out = ImageOps.filter(f, ImageOps.FILTER_MONO)
        val p = out.pixels[0]
        assertEquals((p shr 16) and 0xFF, (p shr 8) and 0xFF)
        assertEquals((p shr 8) and 0xFF, p and 0xFF)
    }

    @Test
    fun centerCropKeepsTargetAspect() {
        val out = ImageOps.centerCrop(frame(400, 200), 1.0)
        assertEquals(out.width, out.height)
        assertEquals(200, out.width)
    }

    @Test
    fun cropAspectsMatchTheirNames() {
        assertEquals(0.0, ImageOps.cropAspect(0), 0.0001)
        assertEquals(1.0, ImageOps.cropAspect(1), 0.0001)
        assertEquals(0.8, ImageOps.cropAspect(2), 0.0001)
        assertEquals(16.0 / 9.0, ImageOps.cropAspect(3), 0.0001)
        assertEquals(9.0 / 16.0, ImageOps.cropAspect(4), 0.0001)
    }

    @Test
    fun processAppliesEverythingInOrder() {
        val out = ImageOps.process(frame(200, 100, 0xFF808080.toInt()), 10, 0, 0, ImageOps.FILTER_NONE, 1, true, false)
        assertEquals(out.width, out.height)
        assertEquals(100, out.width)
    }
}
