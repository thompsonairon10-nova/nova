package android.os;
/** Host-fixture shim (test classpath only, never shipped). */
public class Handler {
    public Handler(Looper looper) {}
    public Handler() {}
    public boolean post(Runnable r) { return true; }
    public boolean postDelayed(Runnable r, long delayMs) { return true; }
    public void removeCallbacks(Runnable r) {}
}
