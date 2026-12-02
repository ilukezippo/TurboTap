# TurboTap for Android - building

Open this folder in Android Studio, or from a terminal:

```
gradlew assembleDebug          # test build (debug key)
gradlew assembleRelease        # release build
```

Release builds are signed with the TurboTap key when these environment variables are set
(otherwise the debug key is used):

```
TURBOTAP_KEYSTORE=C:\path\to\turbotap-release.jks
TURBOTAP_KEYSTORE_PASSWORD=...
TURBOTAP_KEY_ALIAS=turbotap
TURBOTAP_KEY_PASSWORD=...
```

Keep the keystore safe and never commit it: every future update must be signed with the
same key, or Android refuses to install it over the old version.

## Releases on GitHub

The Windows app and this Android app share the `ilukezippo/TurboTap` repo. Android releases
are tagged `android-v<version>` and are not marked "latest", so the Windows download link keeps
pointing at the Windows build.

To publish a new Android version:

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Add a `## Android <version>` section to `CHANGELOG.md`.
3. Push. If the repository has these secrets, the `Build TurboTap for Android` workflow signs the
   APK, publishes the release and updates the README download button:
   `ANDROID_KEYSTORE_BASE64` (base64 of `turbotap-release.jks`), `ANDROID_KEYSTORE_PASSWORD`,
   `ANDROID_KEY_ALIAS` (`turbotap`), `ANDROID_KEY_PASSWORD`.
   Without the secrets the workflow only checks that the app builds.
