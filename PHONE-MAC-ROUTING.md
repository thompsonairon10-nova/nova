# Nova phone controls

Nova's own screen controls use the Android accessibility service. Its state can be checked as connected, enabled but unbound, or off.

The Clear main chat button uses NovaChat.clearMessages directly and has a confirmation dialog. It does not require accessibility. The source currently offers an accessibility-enable step when a tool reports an accessibility-off wall. A chat message that reaches that wall may therefore receive an irrelevant offer. The specific tool used in the reported turn has not been verified.

The service shutdown guard in the working source invalidates old drives when the service stops or disconnects. Device behavior still needs verification in a newly built and installed version.

## Nova Linux ADB

The bundled ARM64 client is at `$APK_TOOLS_HOME/bin/adb`. Nova’s Linux PATH includes that directory. Nova can check `command -v adb`, `adb version` and `adb devices -l`, then use an already authorized device for supported diagnostics. A client binary alone does not authorize access to the phone. Android confirmations and existing approval gates still apply.
