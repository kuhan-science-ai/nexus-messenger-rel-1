# NEXUS Messenger

NEXUS Messenger is an independent Android messaging application project. This repository contains editable Android Studio source and build configuration.

## Build and run in an Android emulator on Windows

1. Install Android Studio, Git for Windows, JDK 21, Android SDK Platform 37, and Android Build Tools 36.0.0.
2. In Android Studio's SDK Manager, install an Android emulator system image and create a phone virtual device.
3. Clone this repository and open its folder in Android Studio:

   ```powershell
   git clone https://github.com/kuhan-science-ai/nexus-messenger-rel-1.git
   cd nexus-messenger-rel-1
   ```

4. Set Android Studio's Gradle JDK to JDK 21 and let Gradle sync finish.
5. Start your virtual device, then build the debug app from PowerShell using Git Bash:

   ```powershell
   & 'C:\Program Files\Git\bin\bash.exe' scripts/build.sh :app:assembleDebug
   ```

6. In Android Studio choose **Run > Run 'app'** to install and open the app in the running emulator. The APK is also written to `app/build/outputs/apk/debug/app-debug.apk`.

The debug build includes a local UI preview route on the welcome screen for exploring the signed-out app shell. Account and server-backed actions need a configured backend.

## Licensing and included files

This repository contains source code and build configuration under the terms in [LICENSE](LICENSE), plus third-party components with their own license notices. Recovered Discord assets, native libraries, Firebase configuration, signing keys, and the identified recovered resource files are excluded from this GitHub snapshot. Review all component licenses and obtain the rights you need before distributing an app build; this source-only filtering is not a legal clearance.

NEXUS Messenger is an independent project and is not affiliated with or endorsed by Discord Inc.
