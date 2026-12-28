# Orbit for Android

**[Download Orbit.apk](https://github.com/sonusingh35690-a11y/Orbit/releases/download/v1.0.0/Orbit.apk)** · [Release notes and checksum](https://github.com/sonusingh35690-a11y/Orbit/releases/tag/v1.0.0) · Android 8+ · Test build

Orbit opens six social services from one screen. The Android app contains a small WebView browser, shortcuts and a picker for official apps. Each service controls its website, login requirements and supported features.

<img src="docs/home.png" width="300" alt="Orbit home screen on an Android emulator" />

## Phone par kaise use karein

1. Android 8 ya usse naye phone par APK install karke **Orbit** kholo.
2. Instagram, Facebook, YouTube ya X tap karo. Site ke apne page par sign in karo.
3. Reels, Shorts aur Instagram DMs ke shortcuts upar hain. Neeche wale icons se tab badal sakte ho. Ghar wale icon se wapas aa sakte ho.
4. Login block ho toh app ke tile ko daba kar rakho aur **Open in browser** chuno. Hamesha browser chahiye toh upar right mein Settings kholo, **Open links** mein **Browser tabs** select karo.
5. WhatsApp aur Snapchat mein **Open official app** chuno agar install hai. **Try web in Orbit** bhi hai, lekin phone par web version kaam karna zaroori nahi hai.
6. Apna naam badalne ke liye **Settings → Edit display name** kholo.

## What works where

| Service | Entry point | What to expect |
| --- | --- | --- |
| Instagram | [Instagram](https://www.instagram.com/) | Feed, Reels and DMs depend on web support and sign-in. |
| Facebook | [Facebook mobile](https://m.facebook.com/) | Mobile web experience. Some actions may require another app. |
| YouTube | [YouTube mobile](https://m.youtube.com/) | Watch and open Shorts. Use the browser or YouTube app for Google sign-in. |
| X | [X](https://x.com/) | Mobile site. If X rejects the request or login, use the browser or official app. |
| WhatsApp | [WhatsApp Web](https://web.whatsapp.com/) | Offers the installed app, including WhatsApp Business if the regular app is absent. Desktop web is optional. |
| Snapchat | [Snapchat for Web](https://web.snapchat.com/) | Offers the installed app, a browser or a web attempt. Snapchat describes the web experience for desktop. |

Browser mode asks Android for a Custom Tab, then falls back to the available browser or link handler. Browser cookies and Orbit cookies are separate. Opening a site in the browser does not transfer a login into the embedded tab. For user privacy, the browser button opens the service homepage or a known shortcut instead of forwarding private address parameters.

No central account, unified inbox, notification service, camera, microphone, live calls or background automation is included. Websites can show their own ads and may reject embedded browsing or ask for extra verification. An active internet connection and an up-to-date Android System WebView are important.

## Privacy and controls

- Orbit has no backend, telemetry SDK, password input of its own, injected scripts or JavaScript bridge. Website traffic goes to each service and the resources its pages use.
- The only manifest permission is `android.permission.INTERNET`. The file chooser delegates media selection to the Android document picker. The app declines website requests for camera, location and microphone access.
- In-app navigation checks the main page against specific HTTPS hosts for the selected service. Normal external HTTPS links ask before opening outside that tab. Sites can still load third-party resources. Certificate errors are cancelled.
- Tabs use the Android WebView profile on the device. They share the profile and standard web origin rules. Orbit does not create isolated profiles for multiple accounts on the same service. Up to three recent tabs are kept in memory.
- Orbit remembers the display name, sort mode, browser preference and recent app order on the phone. **Settings → Clear browsing data** closes tabs and requests removal of web cookies, cached pages and site storage, then clears recent app order. For a full reset use Android's app storage controls. External browser and official app sessions are managed separately.
- Check the displayed domain before signing in. Only use builds from a source you trust.

## Build and test

The repository uses the standard Android SDK command line tools, with no Gradle or third-party runtime dependencies. Use a Linux environment with Bash, zip, JDK 21 and Android SDK command line tools. Set `ANDROID_HOME` to the SDK root.

```bash
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platforms;android-35" "build-tools;35.0.0" "platform-tools"
bash test.sh
bash build.sh
```

The test command runs 142 route and URL checks. The build script compiles resources with AAPT2 and Java sources with the JDK, runs D8 and zipalign, signs the output and checks its APK signatures. The result is `build/Orbit.apk`. It uses the package `app.sonu.orbit`, minimum API 26 and target API 35. To install on a connected test device use `"$ANDROID_HOME/platform-tools/adb" install -r build/Orbit.apk`.

The default local test keystore is generated in the ignored build directory. A new checkout or GitHub Actions run produces a new local test key. Android updates to an existing install require the same signing key. Uninstalling an old test build removes its local app data. For updates you control, set `ORBIT_KEYSTORE`, `ORBIT_ALIAS` and `ORBIT_PASSWORD` privately before the first build. The signing script expects the same password for the keystore and key. Keep the keystore backed up and out of the repository.

## GitHub

Put the **contents** of this directory at the repository root, including `.github/workflows/android.yml`. On GitHub, **Actions → Build Orbit → Run workflow** builds a test APK on demand. The workflow uploads only the APK as a temporary artifact. It does not publish a release.

## Files

| File | Purpose |
| --- | --- |
| `app/src/main/AndroidManifest.xml` | Permission, package visibility and launcher |
| `app/src/main/java/app/sonu/orbit/Site.java` | Supported sites, approved hosts and shortcuts |
| `MainActivity.java`, `SocialTab.java` | Navigation, lifecycle, site loading, external app handoff and media picker |
| `Home.java`, `Sky.java`, `Visuals.java` | Dashboard, vector artwork and shared UI |
| `tests/SiteTest.java` | JVM regression tests |
| [Device checks](docs/TESTING.md) | Test results and manual checklist |
| [Attribution](NOTICE.md) | Third-party marks and reference material |

Orbit is independent of the listed services. The app provides access to their public web entry points. No official app binaries are bundled.
