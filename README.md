# OK Claude

A tiny Android app: say **"ok claude"**, **"hey claude"**, **"ok ashley"** or **"hey ashley"** and the Claude app opens straight into voice mode. Google Assistant stays your default assistant.

- Wake word: [Vosk](https://alphacephei.com/vosk/), offline, on the phone.
- Hand-off: opens Claude, then an accessibility service presses its "Voice Mode" button.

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
4. Tap **Start listening** once (needed again after a reboot).
