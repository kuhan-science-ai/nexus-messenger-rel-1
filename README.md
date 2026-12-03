# NEXUS Messenger

NEXUS Messenger is an independent Android messaging application project. This repository contains editable Android Studio source and build configuration.

## Open the source in Android Studio

1. Install Android Studio, Git for Windows, JDK 21, Android SDK Platform 37, and Android Build Tools 36.0.0.
2. Clone the repository:

   ```powershell
   git clone https://github.com/kuhan-science-ai/nexus-messenger-rel-1.git
   ```

3. In Android Studio choose **Open**, select the cloned `nexus-messenger-rel-1` folder, and allow Gradle sync to finish. If asked, set the Gradle JDK to JDK 21.
4. To attempt a debug build from PowerShell using Git Bash:

   ```powershell
   cd nexus-messenger-rel-1
   & 'C:\Program Files\Git\bin\bash.exe' scripts/build.sh :app:assembleDebug
   ```

Debug builds use Android Gradle Plugin's machine-local debug signing key. No development or release keystore is published. Release signing still requires a private signing key that you control.

This is a source-only snapshot. Files excluded from the public source copy include recovered Discord resources, assets, native libraries, Firebase configuration, and signing keys. As a result, Gradle sync may work while Android compilation still reports missing resources or native components. Those files were deliberately left out; this repository does not currently promise a buildable APK. Do not copy those excluded files into a public release. Replace missing pieces with assets and libraries that you have permission to distribute, then build again.

If the build succeeds after those replacements, create and start an Android virtual device in **Tools > Device Manager**, select the `app` run configuration, and click **Run**. The debug build has a local UI preview route on the welcome screen for exploring the signed-out app shell. Account and server-backed actions need a configured backend.

## Licensing and included files

This repository contains source code and build configuration under the terms in [LICENSE](LICENSE), plus third-party components with their own license notices. See the component-specific notices before reusing or redistributing them. Source filtering reduces the chance of including files outside the project's public source policy, but it is not legal clearance.

NEXUS Messenger is an independent project and is not affiliated with or endorsed by Discord Inc.


## NEXUS mobile client

For the independently buildable mobile client that uses the existing NEXUS web app and backend, see [nexus-mobile/README.md](nexus-mobile/README.md). Build it with :nexus-mobile:assembleDebug. The original :app module remains a source-only upstream project with some intentionally excluded resources.

