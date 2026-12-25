package dev.violet.gui;

/** Animated violet-to-pink accent and small colour helpers. */
public final class Theme {
    public static int accent(int offset) {
        double t = (Math.sin((System.currentTimeMillis() + offset * 180L) / 700.0) + 1) / 2;
        return mix(0xFF8A2BE2, 0xFFFF4FD8, t);
    }

    public static int mix(int a, int b, double t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int x = a >>> shift & 255, y = b >>> shift & 255;
            out |= (int) (x + (y - x) * t) << shift;
        }
        return out;
    }

    public static int alpha(int color, int alpha) { return color & 0xFFFFFF | alpha << 24; }
}
