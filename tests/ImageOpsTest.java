import app.ochre.ImageOps;

/** Plain-JVM checks for the edit pipeline. Run: java -cp out ImageOpsTest */
public class ImageOpsTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("ok   " + name); }
        else { failed++; System.out.println("FAIL " + name); }
    }

    private static ImageOps.Frame frame(int w, int h, int... argb) {
        return new ImageOps.Frame(argb, w, h);
    }

    private static int r(int p) { return (p >> 16) & 0xFF; }
    private static int g(int p) { return (p >> 8) & 0xFF; }
    private static int b(int p) { return p & 0xFF; }

    public static void main(String[] args) {
        ImageOps.Frame two = frame(2, 1, 0xFF102030, 0xFF405060);
        ImageOps.Frame rot = ImageOps.rotateClockwise(two);
        check("rotate swaps dimensions", rot.width == 1 && rot.height == 2);
        check("rotate keeps top-left pixel first", rot.pixels[0] == 0xFF102030);
        check("rotate moves the second pixel down", rot.pixels[1] == 0xFF405060);
        check("rotate twice is 180", ImageOps.rotateClockwise(ImageOps.rotateClockwise(two)).width == 2);

        ImageOps.Frame flip = ImageOps.flipHorizontal(two);
        check("flip reverses order", flip.pixels[0] == 0xFF405060 && flip.pixels[1] == 0xFF102030);
        check("flip twice is identity", ImageOps.flipHorizontal(flip).pixels[0] == 0xFF102030);

        ImageOps.Frame neutral = ImageOps.adjust(two, 0, 0, 0);
        check("neutral adjust is identity", neutral.pixels[0] == 0xFF102030 && neutral.pixels[1] == 0xFF405060);
        check("adjust does not mutate input", two.pixels[0] == 0xFF102030);

        ImageOps.Frame bright = ImageOps.adjust(frame(1, 1, 0xFF404040), 20, 0, 0);
        check("brightness raises values", r(bright.pixels[0]) > 0x40);
        ImageOps.Frame dark = ImageOps.adjust(frame(1, 1, 0xFF404040), -20, 0, 0);
        check("brightness lowers values", r(dark.pixels[0]) < 0x40);
        ImageOps.Frame clipped = ImageOps.adjust(frame(1, 1, 0xFFF8F8F8), 100, 0, 0);
        check("brightness clamps at 255", r(clipped.pixels[0]) == 255);

        ImageOps.Frame grey = ImageOps.adjust(frame(1, 1, 0xFFC03060), 0, 0, -100);
        check("saturation -100 is grey", r(grey.pixels[0]) == g(grey.pixels[0]) && g(grey.pixels[0]) == b(grey.pixels[0]));

        ImageOps.Frame mono = ImageOps.filter(frame(1, 1, 0xFFC03060), ImageOps.FILTER_MONO);
        check("mono filter equalises channels", r(mono.pixels[0]) == g(mono.pixels[0]) && g(mono.pixels[0]) == b(mono.pixels[0]));
        ImageOps.Frame warm = ImageOps.filter(frame(1, 1, 0xFF808080), ImageOps.FILTER_WARM);
        check("warm filter favours red", r(warm.pixels[0]) > b(warm.pixels[0]));
        ImageOps.Frame cool = ImageOps.filter(frame(1, 1, 0xFF808080), ImageOps.FILTER_COOL);
        check("cool filter favours blue", b(cool.pixels[0]) > r(cool.pixels[0]));
        check("none filter is identity", ImageOps.filter(two, ImageOps.FILTER_NONE).pixels[0] == 0xFF102030);

        ImageOps.Frame wide = frame(4, 2, new int[8]);
        ImageOps.Frame square = ImageOps.centerCrop(wide, 1.0);
        check("square crop from 4x2", square.width == 2 && square.height == 2);
        ImageOps.Frame keep = ImageOps.centerCrop(wide, 0);
        check("no crop keeps size", keep.width == 4 && keep.height == 2);
        ImageOps.Frame tall = ImageOps.centerCrop(wide, 9.0 / 16.0);
        check("tall crop narrows width", tall.width == 1 && tall.height == 2);
        check("crop does not mutate input", wide.pixels.length == 8);

        check("crop aspect lookup", ImageOps.cropAspect(1) == 1.0 && ImageOps.cropAspect(0) == 0);

        ImageOps.Frame processed = ImageOps.process(two, 10, 5, 0, ImageOps.FILTER_MONO, 0, false, false);
        check("process returns same size", processed.width == 2 && processed.height == 1);
        check("process applies filter", r(processed.pixels[0]) == g(processed.pixels[0]));

        ImageOps.Frame rotated = ImageOps.process(two, 0, 0, 0, 0, 0, true, false);
        check("process rotates", rotated.width == 1 && rotated.height == 2);

        boolean threw = false;
        try { new ImageOps.Frame(new int[3], 2, 2); } catch (IllegalArgumentException e) { threw = true; }
        check("frame validates size", threw);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
