# Minecraft Mod List (CMP)

Кроссплатформенное клиентское приложение на **Compose Multiplatform (CMP)** со списком модов для Minecraft, использующее структуру данных API [Modrinth](https://docs.modrinth.com/api/).

---

## Архитектура и стек технологий

- **Язык:** Kotlin Multiplatform (2.4.20)
- **UI:** Compose Multiplatform (1.12.1) + Material 3
- **Архитектура:** Clean Architecture + MVI (Model-View-Intent)
  - `domain`: контракт `ModRepository` (`getMods()`, `getModById(id)`)
  - `data`: моковая реализация `MockModRepository` со статическими данными `mockMods`
  - `ui`: стейт-холдеры `ModListViewModel` и `ModDetailViewModel`, интенты `ModListIntent` и `ModDetailIntent`, подписка через `collectAsStateWithLifecycle()`
- **Навигация:** JetBrains `org.jetbrains.androidx.navigation3:navigation3-ui` (Navigation 3) с типобезопасными ключами `NavKey` и зеркальными анимациями переходов
- **Загрузка изображений:** Coil 3 (`io.coil-kt.coil3:coil-compose`) + сетевой движок OkHttp
- **Локализация:** `composeResources` с паритетом ключей (RU / EN) и рантайм-переключением через `key(currentLanguage)` и платформенный `LocaleHelper`
- **Динамическая тема:** Переключение светлой и тёмной темы в памяти сессии на базе дизайн-токенов `MaterialTheme`

---

## Запуск проекта

### Требования
- **JDK 17+** (рекомендуется JDK 21)
- **Android SDK** (для запуска Android-версии)

---

### Desktop (JVM)
Запуск десктопного приложения:
```bash
# macOS / Linux
./gradlew :desktopApp:run

# Windows (PowerShell / CMD)
.\gradlew.bat :desktopApp:run
```

Сборка дистрибутива под текущую ОС:
```bash
./gradlew :desktopApp:packageDistributionForCurrentOS
```

---

### Android
Сборка и установка отладочной версии на подключенное устройство или эмулятор:
```bash
# macOS / Linux
./gradlew :androidApp:installDebug

# Windows (PowerShell / CMD)
.\gradlew.bat :androidApp:installDebug
```

Сборка Debug APK (файл появится в `androidApp/build/outputs/apk/debug/`):
```bash
./gradlew :androidApp:assembleDebug
```

---

### Web (Wasm / JS)
Запуск локального dev-сервера веб-приложения:
```bash
# Wasm
./gradlew :webApp:wasmJsBrowserDevelopmentRun

# JavaScript
./gradlew :webApp:jsBrowserDevelopmentRun
```

---

## Проверка проекта

Проверка паритета строковых ресурсов (локализация RU / EN):
```bash
python tools/check-strings.py
```

Проверка компиляции общего модуля:
```bash
./gradlew :shared:compileCommonMainKotlinMetadata
```
