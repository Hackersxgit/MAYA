# MAYA — Android starter project (phone-only workflow)

This project is intended to be opened and built directly on an Android phone using **Code on the Go (CoGo)**.

## Included in v0.1
- Futuristic dark Jetpack Compose interface
- Tap-to-talk using Android SpeechRecognizer
- Spoken replies using Android TextToSpeech (selects an installed English female voice when the engine exposes one)
- Basic command routing: time, date, open settings, greeting

## Not yet included
- True offline “MAYA” wake-word detection / locked-screen listening
- Online AI backend
- Notification, SMS, contacts, calling, or Bluetooth automation

## Build on an Android phone (no PC)
1. Install **Code on the Go** from the official page: https://appdevforall.org/code-on-the-go/ . Do not use old AndroidIDE downloads; AndroidIDE is archived.
2. Open Code on the Go and complete its first-run setup. Allow its requested file access and install/build permissions. Initial setup may need Wi-Fi and several GB of free storage.
3. Download and extract `MAYA-Android-Starter.zip` using your phone's file manager. Keep the `MAYA` folder intact.
4. In Code on the Go choose **Open existing project** and select the extracted `MAYA` project folder (the folder containing `settings.gradle.kts`).
5. Let Gradle sync finish. Then use **Quick Run / Build** to assemble and install the debug APK.
6. Open MAYA and grant microphone permission when prompted.

## Wake-word and Android limitations
The starter does not claim to have an always-on wake word. A real offline “MAYA” detector needs a local keyword-spotting model and an Android microphone foreground service. Start listening while MAYA is open and visible; Android restricts microphone foreground-service starts from the background. On Android 11, the microphone service must declare the microphone foreground-service type. Battery optimization can also stop long-running background work on some devices. After a phone restart, the user may need to open MAYA and start listening again.

## Notes
- This is source code, not a prebuilt APK.
- The camera command uses a common package-name fallback and may need adjustment for a specific phone.
- SpeechRecognizer may use the phone's installed recognition service and may require internet; it is not the offline wake-word engine.
- Never put a private AI API key directly inside the APK.
