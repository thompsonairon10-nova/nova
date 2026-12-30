# NovaPhone avatar history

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


## Build 352
Running tool steps select the laptop even when the display label just says “Searching” or “Reading”. Debugging and repair steps select the glasses animation. Work takes priority during narration. A thinking phase or a busy turn awaiting output shows the thinking portrait. Streaming text and ordinary voice playback show the chat portrait. The original logo returns at rest. The GIF decoder falls back to a still of the same activity if animation is unsupported.

Check on device by starting a multi-second terminal command, waiting for the answer and then playing the answer aloud. Check the header during each phase and confirm the cabinet shortcut is still accessible.

## Build 353
The avatar reads the displayed header after the status hold and swap decisions. During gaps in work, a retained editing label continues to select the working animation, including when speech or streamed text is active. An active diff during a busy turn also selects work. A completed file-count badge alone does not keep the avatar working.

Regression coverage in tests/HeaderCheck.kt uses the actual header gap and display functions. On the phone, check a multi-file edit with narration and short gaps, then confirm that the header returns to the chat portrait during the spoken answer and the original logo at rest.

## Build 354 — one working portrait
All running tools and activity labels for editing, coding, diffs, building, debugging, terminal commands and automation select the typing laptop portrait. This supersedes the separate debugging portrait from earlier versions. Speech playback and incoming text cannot replace an active task. During narration a mouth overlay follows the rendered sound level. The chat face returns for ordinary speech. The thinking pose and idle logo remain separate.

On-device checks should include a multi-file edit, debugging with narration, a terminal command, and a reply after work completes. Confirm continuous typing, mouth movement while narrating and a return to idle at the end. WorkCheck covers the label and active step inputs separately.

## Build 355 — painting and glasses

Design tasks and edits to visual assets use the painting clip. Technical work such as debugging a UI keeps the laptop. DesignCheck covers speech overlap, held labels and returning to idle. Glasses are drawn after the portrait and mouth in normalized coordinates, with a separate fit for each pose. The idle logo remains unchanged.

On Android, check the rims over a full loop for thinking, typing and painting. Play a spoken chat reply and confirm the lips move while the glasses remain aligned. Check that tapping any pose opens the cabinet.
