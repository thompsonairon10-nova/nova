package android.graphics;

/**
 * Host shim for android.graphics.Color (vc118-B, coordinator):
 * the android.jar stub throws "Stub!" from every method,
 * which made any host fixture touching a class whose static
 * init packs a colour (NovaConnectors.TILE_COLORS) die with
 * ExceptionInInitializerError. This shim shadows the stub on
 * the fixture classpath -- the same pattern as the existing
 * Looper / Handler / Base64 shims -- and implements the
 * packing faithfully (alpha in the top byte, then r, g, b),
 * exactly as the real android.graphics.Color does. It
 * changes no check: fixtures that pin colour values now
 * compare real packed ints instead of never running.
 */
public final class Color {
    public static int rgb(int red, int green, int blue) {
        return (0xFF << 24) | (red << 16) | (green << 8) | blue;
    }

    public static int argb(int alpha, int red, int green, int blue) {
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    // vc206 (Section D): the channel extractors join -
    // NovaSettingsLook.fadeColor reads them, and the
    // AppearanceFixture's fade legs need the real bit
    // math on host, exactly as argb/rgb above.
    public static int alpha(int color) {
        return color >>> 24;
    }

    public static int red(int color) {
        return (color >> 16) & 0xFF;
    }

    public static int green(int color) {
        return (color >> 8) & 0xFF;
    }

    public static int blue(int color) {
        return color & 0xFF;
    }

    private Color() {
    }
}
