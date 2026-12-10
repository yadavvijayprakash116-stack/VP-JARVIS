# V.P. JARVIS Android starter

This is an initial Android starter project (Kotlin). It provides:
- Hindi speech recognition using Android's speech recognizer
- Text-to-speech replies
- Launch Termux
- Send a typed/recognized shell command to Termux:RUN_COMMAND
- A basic confirmation prompt for a small set of destructive command patterns

## Important limitations
- This starter does not contain an offline large language model or online AI API yet.
- Android speech recognition may use an online service depending on the device.
- Termux must be installed from a compatible source, and its RUN_COMMAND integration must be configured.
- The app sends commands to Termux; it does not reliably capture the terminal's stdout/stderr yet.
- Android/Termux version differences may require adjustments.
- Do not run commands you do not understand. The destructive-command filter is only a basic guard, not a complete security boundary.

## Termux setup
1. Install Termux from a trusted, compatible source. Avoid mixing Termux and its add-ons from different sources.
2. Open Termux and run:
   `pkg update`
   `pkg install python`
3. In `~/.termux/termux.properties`, set:
   `allow-external-apps = true`
4. Restart Termux.
5. Grant V.P. JARVIS the Termux RUN_COMMAND permission when Android prompts. If no prompt appears, check Android app permissions and Termux documentation.

## Build
Use Android Studio with JDK 17 and Android SDK 35, or push this project to GitHub and run the included Actions workflow. The workflow uploads `app-debug.apk` as an artifact.

The repository needs a Gradle wrapper for reproducible local builds; GitHub's hosted runner has Gradle installed, and the workflow uses it directly.
