**English** · [Русский](https://github.com/rovaleo29-ui/Bubble-Pop/blob/master/README.ru.md)

# Bubble Pop

A native Android game where you pop bubbles, build up your score, and try to beat your best. Works offline.

[Get it on RuStore](https://www.rustore.ru/catalog/app/ru.bubblepop.antistress)

## How it works

- [`BubbleView`](app/src/main/java/com/example/bubblepop/BubbleView.kt) draws bubbles with Android Canvas, handles touch input, and animates the particles.
- [`MainActivity`](app/src/main/java/com/example/bubblepop/MainActivity.kt) updates the score, saves the high score on the device, and handles sound and haptic feedback.

**Stack:** Kotlin, Android SDK, AndroidX, and Gradle. Requires Android 7.0 or later (API 24+).

## Build locally

Open the project in Android Studio, install Android SDK 36, and run the `app` configuration on a device or emulator. To build a debug APK from the terminal:

```sh
./gradlew assembleDebug
```

On Windows, run `gradlew.bat assembleDebug`.
