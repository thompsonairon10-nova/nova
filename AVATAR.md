# NovaPhone 350 • 15.5.258

The avatar integration is ported to the public source tree. The local workshop APK was built separately from build 349. No database migration or pairing operation is part of this change. Android may refuse an in-place downgrade. Do not uninstall to downgrade, as doing so can erase local data and pairing.

The existing chat header uses the original logo when idle. During a visible turn, NovaAvatarMode selects the chat portrait or the working and debugging animations from current step metadata. Speech takes priority. Tapping the avatar keeps the cabinet shortcut. The interactive preview controls are not present in the app.

NovaMouth decodes the existing locally rendered speech file on a worker thread. It maps PCM energy to mouth opening at the player's current position. This is amplitude animation, not phoneme recognition. Decoder errors leave the mouth closed. No microphone permissions, new remote calls or voice settings are needed.

## Device verification
1. Confirm version 15.5.258 and the original idle mark. Tap it to check the cabinet shortcut.
2. Send a normal message. Check that the portrait appears and returns to the logo after the reply.
3. Run a terminal command and a coding task. Check the typing animation. Run a debug step with visible debug metadata and check the glasses portrait.
4. Play a spoken reply with distinct pauses. Check lip motion, silence, interruption and a second utterance. Check switching apps and returning.
5. Verify header spacing, step label, composer and keyboard with normal and large font sizes.

Keep personalized APKs, signing credentials and the source photograph private.

## Mode checks

Run from the repository root with Kotlin and Java available.

```sh
kotlinc project/src/com/nova/agent/NovaAvatarMode.kt tests/AvatarCheck.kt -include-runtime -d /tmp/NovaAvatarCheck.jar
java -jar /tmp/NovaAvatarCheck.jar
```
