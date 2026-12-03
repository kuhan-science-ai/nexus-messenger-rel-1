# NEXUS Mobile

This is an Android client for the existing NEXUS web app. It tries the mobile responsive NEXUS site at `https://nexus-iisert.pages.dev` and uses its existing Firebase sign-in, messaging, friend requests, calls, and backend when reachable.

The native shell adds Messages/Friends shortcuts, Android media permission handling for voice/video calls, file selection, safe HTTPS navigation, and a temporary WebView cache clear. Clearing temporary cache keeps cookies and local site storage, so it should keep the current sign-in. The app includes only two simple icons derived from the website's `MessagesSquare` and `Users` icons. It does not bundle the website's other artwork or assets.

If the hosted site cannot load, the app opens an **Offline Preview** automatically. That preview has interactive sample screens for messages, friend requests, calls/video controls, circles, and cache management. Preview actions are simulated and do not contact the backend or represent real accounts. Use **Try live site** or the app menu's **Connect to live NEXUS** once the emulator has working DNS/internet to switch to real sign-in and backend features.

## Build and run

Open the repository root in Android Studio, let Gradle sync, select the `nexus-mobile` configuration, and run it on an Android virtual device. Use JDK 21 and Android SDK Platform 37. Make sure the emulator has working internet because the app loads the hosted NEXUS site and its API. Or from PowerShell in the cloned repository:

```powershell
& 'C:\Program Files\Git\bin\bash.exe' scripts/build.sh :nexus-mobile:assembleDebug
```

APK: `nexus-mobile/build/outputs/apk/debug/nexus-mobile-debug.apk`.

To install and open the build on a running emulator from PowerShell:

```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" install -r nexus-mobile/build/outputs/apk/debug/nexus-mobile-debug.apk
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.nexus.mobile/.MainActivity
```

The existing `:app` module remains a source-only upstream module and may still lack excluded resources for a standalone build. The NEXUS mobile wrapper is the independent build target. Sign in through the app with your own NEXUS account; never share passwords or sign-in codes. Google sign-in popups can be restricted in embedded browsers, so use the site's email/password option or open the site in the browser if needed. If the app shows a blank page, first check that the emulator itself has internet access, then use the top-right menu and choose **Reload page**.

The app uses the existing hosted service for now. A separate backend deployment is not necessary. A custom `api.<your-domain>` name can later point to the same Cloudflare Worker after setting up a domain in Cloudflare; keep credentials and production secrets in service configuration, not this Android repo.
