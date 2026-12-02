package android.util;
/** Host-fixture shim (test classpath only, never shipped). */
public final class Base64 {
    public static final int DEFAULT = 0;
    public static final int NO_WRAP = 2;
    public static final int URL_SAFE = 8;
    public static String encodeToString(byte[] input, int flags) {
        if ((flags & URL_SAFE) != 0) return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(input);
        return java.util.Base64.getEncoder().encodeToString(input);
    }
    public static byte[] decode(String str, int flags) {
        return java.util.Base64.getMimeDecoder().decode(str);
    }
}
