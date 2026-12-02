package com.nova.agent;

import android.app.Activity;
import android.webkit.WebView;

/** Host-fixture stub (test classpath only, never shipped): the
 *  real NovaBridge needs a device; fixtures exercise only the
 *  null-bridge paths of the classes that reference it. */
public class NovaBridge {
    public interface NativeEvents {
        void onEvent(String event, Object[] args);
    }

    public static volatile NativeEvents nativeEvents;

    public NovaBridge(Activity activity, WebView webView) {}

    public String encryptSecret(String plaintext) { return "BLOCKED: stub"; }

    public String decryptSecret(String token) { return "BLOCKED: stub"; }

    public String secretVaultStatus() { return "STATE: unavailable: stub"; }

    public String takeScreenshot() { return "BLOCKED: stub"; }
}
