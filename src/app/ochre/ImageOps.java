package app.ochre;

/**
 * Every pixel operation Ochre performs, as plain Java over ARGB int arrays.
 * Keeping it free of android.* means the whole edit pipeline can be tested on a
 * desktop JVM, which is exactly what the tests do.
 */
public final class ImageOps {

    public static final int FILTER_NONE = 0;
    public static final int FILTER_MONO = 1;
    public static final int FILTER_WARM = 2;
    public static final int FILTER_COOL = 3;
    public static final int FILTER_FADE = 4;

    public static final String[] FILTER_NAMES = {"None", "Mono", "Warm", "Cool", "Fade"};
    public static final String[] CROP_NAMES = {"Original", "Square", "4:5", "16:9", "9:16"};

    public static final class Frame {
        public final int[] pixels;
        public final int width;
        public final int height;

        public Frame(int[] pixels, int width, int height) {
            if (pixels.length != width * height) throw new IllegalArgumentException("pixel count mismatch");
            this.pixels = pixels;
            this.width = width;
            this.height = height;
        }

        public Frame copy() {
            int[] clone = new int[pixels.length];
            System.arraycopy(pixels, 0, clone, 0, pixels.length);
            return new Frame(clone, width, height);
        }
    }

    private ImageOps() {}

    private static int clamp(int value) {
        return value < 0 ? 0 : (value > 255 ? 255 : value);
    }

    private static int channel(int pixel, int shift) {
        return (pixel >> shift) & 0xFF;
    }

    private static int pack(int alpha, int r, int g, int b) {
        return (alpha << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    /** 90 degrees clockwise. */
    public static Frame rotateClockwise(Frame in) {
        int w = in.width, h = in.height;
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int nx = h - 1 - y;
                int ny = x;
                out[ny * h + nx] = in.pixels[y * w + x];
            }
        }
        return new Frame(out, h, w);
    }

    public static Frame flipHorizontal(Frame in) {
        int w = in.width, h = in.height;
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                out[y * w + (w - 1 - x)] = in.pixels[y * w + x];
            }
        }
        return new Frame(out, w, h);
    }

    /**
     * brightness/contrast/saturation, each in -100..100. 0,0,0 returns the
     * pixels untouched (the tests pin that down).
     */
    public static Frame adjust(Frame in, int brightness, int contrast, int saturation) {
        if (brightness == 0 && contrast == 0 && saturation == 0) return in.copy();

        double brightOffset = brightness * 2.55;
        double contrastValue = contrast * 2.55;
        double contrastFactor = (259.0 * (contrastValue + 255.0)) / (255.0 * (259.0 - contrastValue));
        double satFactor = 1.0 + (saturation / 100.0);

        int[] out = new int[in.pixels.length];
        for (int i = 0; i < in.pixels.length; i++) {
            int pixel = in.pixels[i];
            int a = channel(pixel, 24);
            double r = channel(pixel, 16);
            double g = channel(pixel, 8);
            double b = channel(pixel, 0);

            r = contrastFactor * (r - 128) + 128 + brightOffset;
            g = contrastFactor * (g - 128) + 128 + brightOffset;
            b = contrastFactor * (b - 128) + 128 + brightOffset;

            double luma = 0.299 * r + 0.587 * g + 0.114 * b;
            r = luma + (r - luma) * satFactor;
            g = luma + (g - luma) * satFactor;
            b = luma + (b - luma) * satFactor;

            out[i] = pack(a, (int) Math.round(r), (int) Math.round(g), (int) Math.round(b));
        }
        return new Frame(out, in.width, in.height);
    }

    public static Frame filter(Frame in, int filterId) {
        if (filterId <= FILTER_NONE) return in.copy();
        int[] out = new int[in.pixels.length];
        for (int i = 0; i < in.pixels.length; i++) {
            int pixel = in.pixels[i];
            int a = channel(pixel, 24);
            int r = channel(pixel, 16);
            int g = channel(pixel, 8);
            int b = channel(pixel, 0);
            switch (filterId) {
                case FILTER_MONO: {
                    int luma = (int) Math.round(0.299 * r + 0.587 * g + 0.114 * b);
                    out[i] = pack(a, luma, luma, luma);
                    break;
                }
                case FILTER_WARM:
                    out[i] = pack(a, (int) (r * 1.08 + 12), g, (int) (b * 0.90 - 6));
                    break;
                case FILTER_COOL:
                    out[i] = pack(a, (int) (r * 0.90 - 6), g, (int) (b * 1.08 + 12));
                    break;
                case FILTER_FADE:
                    out[i] = pack(a, (int) (r * 0.80 + 38), (int) (g * 0.80 + 38), (int) (b * 0.80 + 38));
                    break;
                default:
                    out[i] = pixel;
            }
        }
        return new Frame(out, in.width, in.height);
    }

    /** Crops around the centre to the requested width/height ratio. 0 keeps the frame. */
    public static Frame centerCrop(Frame in, double targetAspect) {
        if (targetAspect <= 0) return in.copy();
        double current = (double) in.width / in.height;
        int cropW = in.width;
        int cropH = in.height;
        if (current > targetAspect) {
            cropW = Math.max(1, (int) Math.round(in.height * targetAspect));
        } else if (current < targetAspect) {
            cropH = Math.max(1, (int) Math.round(in.width / targetAspect));
        }
        if (cropW == in.width && cropH == in.height) return in.copy();

        int startX = (in.width - cropW) / 2;
        int startY = (in.height - cropH) / 2;
        int[] out = new int[cropW * cropH];
        for (int y = 0; y < cropH; y++) {
            System.arraycopy(in.pixels, (startY + y) * in.width + startX, out, y * cropW, cropW);
        }
        return new Frame(out, cropW, cropH);
    }

    public static double cropAspect(int cropIndex) {
        switch (cropIndex) {
            case 1: return 1.0;
            case 2: return 4.0 / 5.0;
            case 3: return 16.0 / 9.0;
            case 4: return 9.0 / 16.0;
            default: return 0;
        }
    }

    /** The full pipeline in the order the screen applies it. */
    public static Frame process(Frame in, int brightness, int contrast, int saturation,
                                int filterId, int cropIndex, boolean rotate, boolean flip) {
        Frame frame = in.copy();
        if (rotate) frame = rotateClockwise(frame);
        if (flip) frame = flipHorizontal(frame);
        frame = centerCrop(frame, cropAspect(cropIndex));
        frame = adjust(frame, brightness, contrast, saturation);
        frame = filter(frame, filterId);
        return frame;
    }
}
