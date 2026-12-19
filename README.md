# Minecraft Mod List (CMP)

Кроссплатформенное клиентское приложение на **Compose Multiplatform (CMP)** со списком модов для Minecraft. Данные берутся из живого API [Modrinth](https://docs.modrinth.com/api/).

---

## Архитектура и стек технологий

- **Язык:** Kotlin Multiplatform (2.4.20)
- **UI:** Compose Multiplatform (1.12.1) + Material 3
- **Архитектура:** Clean Architecture + MVI (Model-View-Intent)
  - `domain`: контракт `ModRepository` (`getMods(query, offset, limit)`, `getModById(id)`), модель страницы `ModPage` и тип ошибки `ModError`
  - `data`: `NetworkModRepository` → `ModrinthApi` (Ktor) → DTO-модели ответа (`data/remote/dto`) → мапперы в доменную модель
  - `ui`: стейт-холдеры `ModListViewModel` и `ModDetailViewModel`, интенты `ModListIntent` и `ModDetailIntent`, состояние отдаётся наружу через `StateFlow`, подписка через `collectAsStateWithLifecycle()`
- **Сеть:** Ktor Client (`ktor-client-core` + `ContentNegotiation`) и `kotlinx.serialization` с `ignoreUnknownKeys = true`
  - движок клиента собирается под каждый таргет через `expect`/`actual`: `OkHttp` для Android и JVM, `Js` для JS и Wasm
- **Асинхронность:** корутины; поиск с задержкой ввода и отменой предыдущего запроса (`collectLatest`), бесконечная прокрутка страницами по 20 записей, разбор ответа и склейка страниц на `Dispatchers.Default`
- **Обработка ошибок:** `CancellationException` не перехватывается, ошибки сети и сервера показываются экраном «Повторить», ошибка докрутки списка не сбрасывает уже загруженное
- **Навигация:** JetBrains `org.jetbrains.androidx.navigation3:navigation3-ui` (Navigation 3) с типобезопасными ключами `NavKey` и зеркальными анимациями переходов
- **Загрузка изображений:** Coil 3 (`io.coil-kt.coil3:coil-compose`) + сетевой движок OkHttp
- **Локализация:** `composeResources` с паритетом ключей (RU / EN) и рантайм-переключением через `key(currentLanguage)` и платформенный `LocaleHelper`
- **Описание мода:** markdown из API рендерится своим `MarkdownText` (заголовки, списки, цитаты, код, жирный/курсив) без сторонних зависимостей
- **Хранилище:** собственный `KeyValueStore` (`getString`/`putString`/`remove`) с `expect fun createKeyValueStore()` и реализациями под каждый таргет: `SharedPreferences` на Android, файлы в `~/.minecraftmodlist/store` на Desktop JVM, `localStorage` в JS и Wasm
- **Настройки:** тема, язык, последний поисковый запрос и избранное хранятся в `AppPreferences` (JSON в хранилище, `StateFlow` наружу); битая запись настроек считается отсутствующей
- **Офлайн-кэш:** успешные ответы поиска и карточки мода сохраняются в то же хранилище; при ошибке сети репозиторий отдаёт сохранённые данные, а экран показывает баннер «Нет сети — показаны сохранённые данные»
- **Избранное:** звёздочка на карточке и в шапке детального экрана, фильтр «Избранное» в списке; список избранного работает без сети
- **Адаптив:** ширина окна измеряется через `BoxWithConstraints` — сетка каталога сама перестраивается от 1 до 3 колонок (`GridCells.Adaptive`), а детальный экран на широком окне становится двухколоночным (шапка слева, описание справа)
- **Платформенная фича:** экспорт избранного в файл — Desktop сохраняет его в `~/minecraftmodlist/exports` и показывает путь, Android — в каталог приложения, браузер (JS/Wasm) скачивает файл
- **Динамическая тема:** Светлая и тёмная темы на базе дизайн-токенов `MaterialTheme`, выбор переживает перезапуск приложения

---

## Настройка адреса API

Адрес API в исходном коде не хранится: он генерируется в `ApiConfig.BASE_URL` задачей `:shared:generateApiConfig` на этапе сборки.

Перед первой сборкой добавьте адрес в `local.properties` в корне проекта:

```properties
# local.properties
sdk.dir=C\:\\path\\to\\Android\\SDK
modrinthApiUrl=https://api.modrinth.com/v2/
```

Варианты передачи адреса (любой из них):

```bash
# переменная окружения
export MODRINTH_API_URL=https://api.modrinth.com/v2/

# параметр Gradle
./gradlew :desktopApp:run -PmodrinthApiUrl=https://api.modrinth.com/v2/
```

Если адрес не задан, сборка останавливается с сообщением `Не задан адрес API...`.

Используемые эндпоинты Modrinth:

| Метод | Эндпоинт | Назначение |
| --- | --- | --- |
| `GET` | `/v2/search` | поиск и постраничная выдача каталога |
| `GET` | `/v2/project/{id}` | карточка мода |
| `GET` | `/v2/project/{id}/version` | версии мода (для зависимостей) |
| `GET` | `/v2/projects?ids=[...]` | имена проектов-зависимостей |
| `GET` | `/v2/team/{id}/members` | автор мода |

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

Проверка компиляции общего модуля и всех таргетов:
```bash
./gradlew :shared:compileCommonMainKotlinMetadata
./gradlew :shared:compileKotlinJvm :androidApp:assembleDebug :shared:compileKotlinJs :shared:compileKotlinWasmJs
```
