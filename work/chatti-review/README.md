# Chatti Universal Runtime + Android SDK Two-Way Adapter

## 1. Run Chatti Standalone Runtime (Zero API Keys)
```bash
cd chatti
pip install -e .
chatti serve --host 0.0.0.0 --port 8765
```

## 2. Connect Your Android SDK App
1. Copy `android_sdk_adapter/src/main/java/com/example/app/chatti/*.kt` into your Android project.
2. Add the permissions and service declaration from `android_sdk_adapter/AndroidManifest_snippet.xml`.
3. Implement `ActiveHostModelProvider` wrapping your Android app active LLM client/model.
4. Start `ChattiAndroidAdapter.startCallbackServer(port = 9105)` and send packets via `sendWorkPacket(...)`.
