**Русский** · [English](https://github.com/rovaleo29-ui/Bubble-Pop)

# Bubble Pop: Антистресс

Нативная игра для Android: лопай пузырьки, собирай очки и побивай свой рекорд. Работает без интернета.

[Скачать в RuStore](https://www.rustore.ru/catalog/app/ru.bubblepop.antistress)

## Как устроена игра

- [`BubbleView`](app/src/main/java/com/example/bubblepop/BubbleView.kt) рисует пузырьки через Android Canvas, обрабатывает касания и анимирует частицы.
- [`MainActivity`](app/src/main/java/com/example/bubblepop/MainActivity.kt) обновляет счёт, сохраняет рекорд локально и отвечает за звук и вибрацию.

**Стек:** Kotlin, Android SDK, AndroidX, Gradle. Для запуска нужен Android 7.0 или новее (API 24+).

## Локальная сборка

Открой проект в Android Studio, установи Android SDK 36 и запусти конфигурацию `app` на устройстве или эмуляторе. Для сборки отладки из терминала:

```sh
./gradlew assembleDebug
```

В Windows: `gradlew.bat assembleDebug`.
