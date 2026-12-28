# Orbit 1.0 device checks

## Local build

The APK was compiled against API 35 and verified with the Android SDK. All 142 JVM assertions passed. They cover six launch URLs, the three shortcuts, exact domain membership, service boundaries and invalid or unsupported addresses. These assertions do not measure website uptime.

The Android package declares `app.sonu.orbit`, version 1.0.0, minimum SDK 26, target SDK 35 and only the internet permission. The APK passed zip alignment and signature verification using schemes v2 and v3. A second clean build produced identical DEX, manifest and resource contents with a different generated test certificate.

## Emulator observations

On an Android 9 emulator, installation and launch succeeded. The home screen showed six services. The Instagram, Facebook, YouTube and X views showed their expected host names. Switching between tabs, the settings menu, sorting, the long-press menu, the WhatsApp and Snapchat choices, the Shorts shortcut and the offline fallback were exercised. Switching to Browser tabs changed the four mobile tile labels. The emulator lacked a working connection to the live services. The loading and error screens were visible.

The Android 15 software emulator did not finish booting during the test. The APK passed an API 35 signature check, but launching it on Android 15 was not verified.

A separate anonymous HTTPS check from the build environment returned HTTP 200 after redirects for the Instagram, Facebook, YouTube, WhatsApp and Snapchat entry pages. Reels and DMs redirected to Instagram sign-in. Shorts redirected to YouTube. X returned HTTP 403 from that environment. These results only describe the public URLs at test time.

No personal account was used. Sign-in, OTP, posting, media upload, live playback, the installed-app handoff and device-specific browser behavior remain unverified. The included GitHub Actions workflow has not run on GitHub.

## Manual test checklist

| Action | Expected result |
| --- | --- |
| Open the APK on a test phone | The dashboard shows six services and three shortcuts. |
| Select Sort and choose Name | Facebook appears first and YouTube last. |
| Hold a tile | A sheet offers Orbit, the browser and the installed app or store. |
| Select an app in the bottom row of a web tab | Orbit changes tabs or offers the desktop-site choices. |
| Open an ordinary off-site HTTPS link | Orbit asks before leaving the selected service. |
| Select a photo from a supported upload form | Android offers a file picker. Cancelling sends no file. |
| Change link preference to Browser tabs | The four mobile tiles reflect the choice. The device browser manages those sessions. |
| Disconnect from the network, open a site and wait | The recovery screen provides Try again and Open in browser. |
| Use Settings → Clear browsing data and cancel | Existing Orbit sites remain. |
| Confirm clearing on a test profile | Tabs close, recent order resets and Orbit requests removal of stored web data. |

## Recheck a build

```bash
bash test.sh
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/aapt2" dump badging build/Orbit.apk
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose build/Orbit.apk
"$ANDROID_HOME/build-tools/35.0.0/zipalign" -c 4 build/Orbit.apk
```
