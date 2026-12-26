# Brisa Launcher

A lightweight home screen for Android TV, written in Kotlin with Android Views. Brisa opens as a regular TV app during development. Home returns to your current launcher. No network permissions, ads or telemetry.

## Start developing

Open this directory in Android Studio. Use JDK 17 or 21 for Gradle, Android SDK Platform 35, Build Tools 35.0.0 and Platform Tools. The project includes Gradle Wrapper 8.11.1. Java and Kotlin target JVM 17.

To use the terminal, configure ANDROID_HOME or local.properties and connect one authorized TV over ADB. Run from the project root.

```sh
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n io.github.juanfelipe1104.brisa.dev/io.github.juanfelipe1104.brisa.MainActivity
```

Brisa Dev uses the local debug certificate and its own preferences. It can coexist with both earlier test APKs. CI builds a temporary debug APK for pull requests and main. CI signatures may differ between runs and from your local key. Use local builds for repeat updates.

## Device checks

- Navigate with the D-pad and open an app. Press Back to return.
- Press the gear for Android settings. Hold OK on the gear or select the logo for personalization.
- Switch between four, five and six columns and change the background. Restart the app to check persistence.
- Check TDT, direct HDMI switching, USB and casting. Hardware inputs and the photo picker depend on firmware.
- Press Home to return to the stock launcher.

The Spanish interface is a prototype. App banners come from installed apps. Preferred packages reflect the initial test device. A partial third row may be visible on some displays.

## Release signing

For personal builds, use Build → Generate Signed Bundle / APK → APK → Create new in Android Studio. Store the keystore outside this checkout, back it up securely and keep its passwords private. Choose release and reuse the same certificate for future releases. Increment versionCode before each release. The release ID io.github.juanfelipe1104.brisa conflicts with the original 0.1.0 test certificate. Switching to your own signing key requires removing that old app once, which deletes its settings. This is unnecessary for Brisa Dev.

## License

Code under Apache-2.0. The alpine background was generated for Brisa.
