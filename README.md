# OK Claude

> **Experimental.** A personal side project, tested on one phone only. It relies on the Claude app's
> current screen layout (the "Voice Mode" button), so a Claude update can break it. Not affiliated
> with Anthropic. Use at your own risk.

A tiny Android app: say **"ok claude"** or **"hey claude"** and the Claude app opens straight into voice mode. Google Assistant stays your default assistant.

- Wake word: [Vosk](https://alphacephei.com/vosk/), offline, on the phone. No audio leaves the device.
- Hand-off: opens Claude, then an accessibility service presses its "Voice Mode" button.
- Locked phone: shows the unlock prompt, then opens Claude once you unlock.

## Build

```sh
./scripts/fetch-model.sh
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Setup on the phone

1. Open OK Claude, allow the microphone.
2. Turn on OK Claude under Settings → Accessibility.
3. Battery: no restrictions (and Autostart on Xiaomi).
4. Tap **Start listening** once. After a reboot it starts again by itself.

## Known limits

- Say the phrase on its own, with a short pause after it. Longer speech is ignored on purpose, to avoid false triggers from videos.
- English only (the small Vosk English model).
- arm64 phones only.
