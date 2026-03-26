# Architecture Decision Records - T-Match

Данный документ фиксирует ключевые инженерные решения проекта T-Match: выбор технологий, архитектурных подходов и инструментов. Каждое решение сопровождается сравнением с альтернативами и обоснованием выбора.

---

## Содержание

1. [Язык: Kotlin](#1-язык-kotlin)
2. [UI-фреймворк: Jetpack Compose](#2-ui-фреймворк-jetpack-compose)
3. [Dependency Injection: Koin](#3-dependency-injection-koin)
4. [Сетевой клиент: Ktor](#4-сетевой-клиент-ktor)
5. [Сериализация: kotlinx.serialization](#5-сериализация-kotlinxserialization)
6. [База данных: Room](#6-база-данных-room)
7. [Загрузка изображений: Coil](#7-загрузка-изображений-coil)
8. [Навигация: Navigation Compose (type-safe)](#8-навигация-navigation-compose-type-safe)
9. [Realtime-коммуникация: Socket.IO](#9-realtime-коммуникация-socketio)
10. [Кодогенерация API: OpenAPI Generator](#10-кодогенерация-api-openapi-generator)
11. [Символьная обработка: KSP](#11-символьная-обработка-ksp)
12. [Аналитика: AppMetrica](#12-аналитика-appmetrica)
13. [Архитектура: Clean Architecture + MVVM](#13-архитектура-clean-architecture--mvvm)
14. [Модульность проекта](#14-модульность-проекта)

---

## 1. Язык: Kotlin

**Выбор:** Kotlin 2.3.20  
**Альтернатива:** Java

| Критерий | Kotlin | Java |
|---|---|---|
| Null-safety | Встроена в систему типов - `String?` vs `String` | Отсутствует на уровне языка, только аннотации `@Nullable` |
| Корутины | Нативная поддержка `suspend`, `Flow`, structured concurrency | Нет - требуется RxJava или CompletableFuture |
| Лаконичность | Data classes, extension functions, scope functions, DSL | Verbose: getters/setters, builders, boilerplate |
| Compose | Jetpack Compose написан на Kotlin и требует Kotlin compiler plugin | Compose недоступен для Java |
| Мультиплатформенность | Kotlin Multiplatform - переиспользование domain-логики | Нет аналога |

**Почему Kotlin:** Jetpack Compose требует Kotlin. Корутины обеспечивают простую и безопасную работу с асинхронностью без callback hell. Null-safety устраняет целый класс NPE-крашей на этапе компиляции. Код в среднем на 30–40% короче, чем на Java, при той же функциональности.

---

## 2. UI-фреймворк: Jetpack Compose

**Выбор:** Jetpack Compose (BOM 2026.03.00) + Material 3  
**Альтернатива:** XML Views + ViewBinding/DataBinding

| Критерий | Jetpack Compose | XML Views |
|---|---|---|
| Парадигма | Декларативная - UI описывается как функция состояния | Императивная - ручное обновление View |
| Boilerplate | Минимальный - один `@Composable` = экран | Много: layout XML + Activity/Fragment + ViewBinding + адаптеры |
| State management | Нативная интеграция с `StateFlow`, `collectAsStateWithLifecycle()` | Ручная подписка через `observe()`, `LiveData`, `DiffUtil` |
| Переиспользование | Composable-функции компонуются свободно | Custom Views сложны в создании и композиции |
| Preview | `@Preview` прямо в IDE без запуска на устройстве | Preview для XML ограничен и не показывает данные |
| Анимации | Встроенный API (`animateFloatAsState`, `AnimatedVisibility`) | Нужны аниматоры, `MotionLayout`, `TransitionManager` |
| Списки | `LazyColumn`/`LazyRow` с автоматическим recycling | `RecyclerView` + `Adapter` + `ViewHolder` - много boilerplate |

**Почему Compose:** Декларативный подход убирает весь boilerplate, связанный с ручным обновлением View-иерархии. Нативная интеграция с `StateFlow` делает реактивный UI тривиальным. Компонентный подход позволяет строить переиспользуемый DesignKit (`DesignKitButton`, `DesignKitTextField`, `DesignKitSwipeCard` и т.д.) - каждый компонент это просто функция. Время разработки UI сокращается в разы по сравнению с XML + RecyclerView + Adapter.

---

## 3. Dependency Injection: Koin

**Выбор:** Koin 4.2.0  
**Альтернатива:** Hilt (Dagger)

| Критерий | Koin | Hilt (Dagger) |
|---|---|---|
| Конфигурация | Kotlin DSL - `module { singleOf(::Impl) bind Interface::class }` | Аннотации `@Module`, `@Provides`, `@Inject`, `@HiltViewModel` |
| Кодогенерация | Нет - runtime DI, не замедляет сборку | Да - annotation processing (KAPT/KSP), замедляет сборку |
| Скорость сборки | Быстрее - нет фазы кодогенерации | Медленнее - Dagger генерирует компоненты на этапе компиляции |
| Мультиплатформенность | Поддерживает Kotlin Multiplatform | Только Android |
| Кривая обучения | Низкая - DSL интуитивный | Высокая - нужно понимать граф Dagger, scopes, components |
| Compose-интеграция | `koinViewModel()`, `koinInject()` - нативная | `hiltViewModel()` - работает, но тянет весь Dagger |
| Тестирование | `koin-test` - простая подмена зависимостей | Robolectric + `@UninstallModules` - сложнее |

**Почему Koin:** В многомодульном проекте с 15+ модулями скорость сборки критична. Koin не требует annotation processing - это экономит время на каждой инкрементальной сборке. DSL-конфигурация (`singleOf`, `factoryOf`, `viewModelOf`) компактна и читаема. Подмена зависимостей в тестах тривиальна. При необходимости миграции на KMP - Koin готов из коробки.

---

## 4. Сетевой клиент: Ktor

**Выбор:** Ktor 3.4.1  
**Альтернатива:** Retrofit (OkHttp)

| Критерий | Ktor | Retrofit |
|---|---|---|
| Язык | Kotlin-first, написан на Kotlin | Java-first, Kotlin через адаптеры |
| Корутины | Нативно - `suspend` функции | Через адаптер `retrofit2-kotlin-coroutines-adapter` |
| Сериализация | Встроенная поддержка `kotlinx.serialization` | Нужен конвертер (Gson/Moshi/kotlinx.serialization) |
| Мультиплатформенность | Поддерживает KMP (iOS, Desktop, Web) | Только JVM/Android |
| Движки | Pluggable: Android, OkHttp, CIO, Darwin | Завязан на OkHttp |
| Конфигурация | DSL: `install(ContentNegotiation)`, `install(Logging)` | Аннотации на интерфейсах |
| OpenAPI совместимость | Генератор OpenAPI создаёт Ktor-клиент нативно | Тоже поддерживается, но как обёртка |

**Почему Ktor:** Ktor спроектирован под Kotlin и корутины - нет мостов между Java и Kotlin. OpenAPI Generator генерирует клиент непосредственно на Ktor с `kotlinx.serialization`, что даёт единый стек без промежуточных адаптеров. Pluggable engine-архитектура позволяет менять HTTP-движок без изменения кода. Мультиплатформенность - прямой путь к KMP при необходимости.

---

## 5. Сериализация: kotlinx.serialization

**Выбор:** kotlinx.serialization 1.10.0  
**Альтернатива:** Gson, Moshi

| Критерий | kotlinx.serialization | Gson | Moshi |
|---|---|---|---|
| Подход | Compile-time кодогенерация через `@Serializable` | Runtime reflection | Codegen + reflection |
| Производительность | Высокая - нет рефлексии в runtime | Низкая - рефлексия дорогая | Средняя |
| Null-safety | Полная поддержка Kotlin-типов | Игнорирует Kotlin nullability | Частичная |
| Мультиплатформенность | KMP-совместима | Только JVM | Только JVM |
| R8/ProGuard | Не требует keep-rules - всё генерируется | Нужны keep-rules для рефлексии | Нужны частично |
| Kotlin-типы | `Instant`, `LocalDate`, `Uuid` - нативно через kotlinx-datetime | Нужны TypeAdapter-ы | Нужны JsonAdapter-ы |

**Почему kotlinx.serialization:** Compile-time подход гарантирует корректность сериализации на этапе сборки, а не в runtime. Нет рефлексии - меньше размер APK, быстрее парсинг. Нативная интеграция с `kotlinx-datetime` позволяет маппить `DateTime → Instant`, `date → LocalDate` без дополнительных адаптеров. OpenAPI Generator генерирует модели с `@Serializable` из коробки - весь pipeline сериализации единый.

---

## 6. База данных: Room

**Выбор:** Room 2.8.4 (с KSP)  
**Альтернатива:** SQLDelight, Realm

| Критерий | Room | SQLDelight | Realm |
|---|---|---|---|
| SQL-верификация | Compile-time проверка SQL-запросов | Compile-time - SQL-first подход | Нет SQL - объектный API |
| Reactive | `Flow<List<T>>` из коробки | `Flow` через расширения | `RealmResults` - свой API |
| Миграции | Встроенная поддержка, схемы экспортируются | Ручные `.sqm` файлы | Автоматические, но ограниченные |
| KMP | С версии 2.7.0+ - поддержка | Полная поддержка | Поддерживает |
| Экосистема | Часть Jetpack - максимальная интеграция с Android | Отдельный проект от CashApp | MongoDB - отдельная экосистема |
| KSP | Поддерживает KSP (быстрее KAPT) | Свой Gradle plugin | Нет |

**Почему Room:** Room - стандарт Jetpack для локального хранения. Compile-time верификация SQL предотвращает runtime-ошибки запросов. Нативная поддержка `Flow` даёт реактивное обновление UI при изменении данных (используется для `MessageDao`, `MatchDao`). KSP-совместимость обеспечивает быструю инкрементальную сборку. Экспорт схем (`core/data/schemas/`) позволяет контролировать миграции.

---

## 7. Загрузка изображений: Coil

**Выбор:** Coil 3.4.0  
**Альтернатива:** Glide, Picasso

| Критерий | Coil | Glide | Picasso |
|---|---|---|---|
| Язык | Kotlin-first | Java (Kotlin-обёртки) | Java |
| Compose | `AsyncImage` - нативная поддержка | Через `accompanist` или кастомную обёртку | Нет нативной поддержки |
| Корутины | Нативно - suspend-функции | Нет - callbacks | Нет |
| Размер библиотеки | ~1500 методов | ~4500 методов | ~850 методов |
| Кэширование | Memory + Disk, настраивается | Memory + Disk, более сложная настройка | Только Memory по умолчанию |
| Поддержка форматов | WEBP, AVIF, SVG, GIF, Video frames | WEBP, GIF | Ограниченная |

**Почему Coil:** Coil написан на Kotlin и спроектирован под Compose - `AsyncImage` компонент работает без обёрток. Использует корутины для загрузки, что вписывается в общий async-стек проекта. Компонент `DesignKitAsyncImage` из DesignKit построен на Coil. Легковесность критична для APK-size.

---

## 8. Навигация: Navigation Compose (type-safe)

**Выбор:** Navigation Compose 2.9.7 с type-safe routes  
**Альтернатива:** Fragment Navigation, Voyager, Decompose

| Критерий | Navigation Compose (type-safe) | Fragment Navigation | Voyager |
|---|---|---|---|
| Типобезопасность | `@Serializable` routes - compile-time проверка аргументов | Bundle + String keys - ошибки в runtime | Типобезопасные, но свой API |
| Граф навигации | Kotlin DSL - `composable<Route.X> { }` | XML navigation graph | Kotlin DSL |
| Аргументы | Data class: `Route.ChatDetail(matchId = "abc")` | `Bundle.putString("matchId", "abc")` | Data class |
| Deep links | Поддерживает | Поддерживает | Ограниченная |
| Jetpack-интеграция | Нативная - часть Jetpack | Нативная | Третья сторона |
| Compose | Нативная | Через `NavHostFragment` + Compose | Нативная |

**Почему Navigation Compose:** Type-safe routes через `@Serializable` sealed классы (`Route.Auth.Login`, `Route.Main.ChatDetail(matchId)`) исключают ошибки передачи аргументов на этапе компиляции. Нет XML-графов - весь граф навигации описан в Kotlin. `NavigationState` инкапсулирует навигационную логику (`navigateToAuth()`, `openChat()`, `openMeetupVerify()`). Является частью Jetpack - гарантированная поддержка Google.

---

## 9. Realtime-коммуникация: Socket.IO

**Выбор:** Socket.IO Client 2.1.2  
**Альтернатива:** Raw WebSocket, gRPC Streaming

| Критерий | Socket.IO | Raw WebSocket | gRPC Streaming |
|---|---|---|---|
| Автоматический reconnect | Да - из коробки с backoff | Нет - реализация вручную | Нет - вручную |
| Rooms/Namespaces | Встроенная поддержка | Нет | Нет (channels - другая концепция) |
| Events | Именованные события (`"new_message"`, `"typing"`) | Только текст/бинарные фреймы | Typed messages |
| Fallback transport | Long-polling → WebSocket | Только WebSocket | HTTP/2 |
| Совместимость с бэкендом | Бэкенд T-Match использует Socket.IO | Нужна своя реализация | Нужен gRPC-сервер |

**Почему Socket.IO:** Бэкенд T-Match построен на Socket.IO - клиент и сервер используют один протокол. Автоматический reconnect с exponential backoff критичен для мобильных сетей, где соединение часто обрывается. Именованные события (`ChatSocketEvent`) делают протокол самодокументирующимся. Fallback на long-polling обеспечивает работу через корпоративные прокси и файрволы.

---

## 10. Кодогенерация API: OpenAPI Generator

**Выбор:** OpenAPI Generator (Kotlin + Ktor + kotlinx.serialization)  
**Альтернатива:** Ручное написание API-клиента

### Как работает

```
openapi.yml → OpenAPI Generator → api_client/generated/
                                   ├── apis/       (AuthApi, ProfileApi, RecommendationsApi, ...)
                                   ├── models/     (DTO с @Serializable)
                                   └── infrastructure/
```

Gradle-таска `generateApiClient` запускает генерацию. Результат - полноценный Kotlin-клиент с Ktor и kotlinx.serialization.

### Конфигурация

- **Генератор:** `kotlin` с библиотекой `jvm-ktor`
- **Пакет:** `com.prod.data.remote.generated`
- **Маппинг типов:** `DateTime → Instant`, `date → LocalDate`, `UUID → Uuid`
- **Сериализация:** `kotlinx_serialization`

### Преимущества перед ручным подходом

| Критерий | OpenAPI Generator | Ручной API-клиент |
|---|---|---|
| Единый контракт | `openapi.yml` - единая спецификация для фронтенда и бэкенда | Контракт в головах разработчиков |
| Синхронизация с бэкендом | Обновил YAML → перегенерировал → компилятор покажет breaking changes | Ручное отслеживание изменений API |
| Типобезопасность | Все DTO, enums, nullable-поля генерируются автоматически | Человеческий фактор - пропущенные поля, неверные типы |
| Скорость | Секунды на генерацию десятков API-классов | Часы на ручное написание |
| Документация | YAML = документация API | Документация отдельно, может устареть |

**Почему OpenAPI Generator:** Это центральное инженерное решение проекта. Спецификация `openapi.yml` служит единым источником правды для клиент-серверного взаимодействия. При изменении API на бэкенде - обновляется YAML, перегенерируется клиент, компилятор Kotlin немедленно показывает все места, где код нужно адаптировать. Это устраняет целый класс ошибок рассинхронизации frontend/backend. Маппинг типов (`DateTime → Instant`, `UUID → Uuid`) обеспечивает корректную работу с временными зонами и идентификаторами без ручной конверсии.

---

## 11. Символьная обработка: KSP

**Выбор:** KSP (Kotlin Symbol Processing) 2.3.6  
**Альтернатива:** KAPT (Kotlin Annotation Processing Tool)

| Критерий | KSP | KAPT |
|---|---|---|
| Скорость сборки | До 2x быстрее - работает с Kotlin-символами напрямую | Медленнее - конвертирует Kotlin → Java stubs → запускает Java APT |
| Язык | Kotlin-native API | Java Annotation Processing API |
| Инкрементальность | Полностью инкрементальная сборка | Ограниченная инкрементальность |
| Совместимость | Room, Moshi, другие библиотеки переходят на KSP | Legacy - поддерживается, но deprecated-path |
| Kotlin-фичи | Понимает sealed classes, inline classes, value classes | Теряет часть Kotlin-информации при конвертации в Java stubs |

**Почему KSP:** В проекте KSP используется для Room compiler. Ускорение сборки до 2x критично при 15+ модулях - каждый `./gradlew build` экономит время. KSP работает с Kotlin AST напрямую, не требуя промежуточной генерации Java stubs, что также снижает потребление памяти при сборке.

---

## 12. Аналитика: AppMetrica

**Выбор:** AppMetrica 8.0.0  
**Альтернатива:** Firebase Analytics, Amplitude

| Критерий | AppMetrica | Firebase Analytics | Amplitude |
|---|---|---|---|
| Хранение данных | Россия (ФЗ-152 compliant) | США (Google Cloud) | США |
| Стоимость | Полностью бесплатный | Бесплатный (ограничения BigQuery) | Freemium |
| Воронки/когорты | Встроенные | Через BigQuery или GA4 | Встроенные |
| Push-аналитика | Интеграция с Яндекс.Директ | Интеграция с Firebase Messaging | Нет |
| Краш-репорты | Встроенные | Через Firebase Crashlytics (отдельный SDK) | Нет |
| Приватность | Соответствует ФЗ-152, данные в РФ | GDPR - данные в ЕС/США | GDPR |

**Почему AppMetrica:** Данные хранятся в России - полное соответствие ФЗ-152 о персональных данных. Полностью бесплатный сервис без ограничений по количеству событий. Встроенные краш-репорты, воронки и когортный анализ из коробки - не нужны дополнительные SDK.

---

## 13. Архитектура: Clean Architecture + MVVM

**Выбор:** Clean Architecture с MVVM на уровне представления  
**Альтернатива:** MVC, MVP, MVI

### Слои архитектуры

```
┌─────────────────────────────────────────────┐
│              Presentation (UI)              │
│  Compose Screens → ViewModel → StateFlow    │
├─────────────────────────────────────────────┤
│                  Domain                     │
│  UseCases → Repository Interfaces → Models  │
├─────────────────────────────────────────────┤
│                   Data                      │
│  Repository Impls → API (generated) / Room  │
│                  → Socket.IO / Prefs        │
└─────────────────────────────────────────────┘
```

### Поток данных

```
Screen (Composable)
  → collectAsStateWithLifecycle()
    → ViewModel (StateFlow<State>)
      → UseCase
        → Repository (interface в domain)
          → API / Room / Socket (реализация в data)
```

### Сравнение

| Критерий | Clean + MVVM | MVC | MVP | MVI |
|---|---|---|---|---|
| Тестируемость | Высокая - каждый слой тестируется изолированно | Низкая - God Activity | Средняя - Presenter тестируем | Высокая |
| Разделение ответственности | Strict - domain не знает об Android | Слабое | Среднее | Strict |
| Compose-совместимость | Нативная - `StateFlow` + `collectAsState` | Не совместимо | Не совместимо | Совместимо, но сложнее |
| Сложность | Средняя | Низкая | Средняя | Высокая (reducer, side effects) |
| Переиспользование | Domain-слой можно переиспользовать в KMP | Нет | Частично | Частично |

### Ключевые паттерны

- **StateFlow** - предсказуемое, потокобезопасное управление состоянием. UI подписывается через `collectAsStateWithLifecycle()`, что автоматически учитывает lifecycle.
- **runSafeCatching** - обёртка над `runCatching`, которая пробрасывает `CancellationException` для корректной работы structured concurrency.
- **Mappers** - DTO из сгенерированного API-клиента преобразуются в доменные модели через маппер-функции (`RecommendationsMapper`, `AuthMapper`, `MatchesMapper`), изолируя domain от деталей API.
- **UserError** - единая иерархия ошибок (`Network`, `InvalidCredentials`, `Conflict`, `ServerError`, `Unknown`) для отображения в UI.
- **Debug Panel** - переключение между `LIVE`, `MOCK`, `JSON_PRESET` источниками данных через `SwitchingRepository`. Позволяет тестировать UI без бэкенда и воспроизводить edge-case сценарии.

**Почему Clean + MVVM:** Чёткое разделение слоёв обеспечивает тестируемость - domain-логика тестируется без Android-зависимостей. MVVM нативно интегрируется с Compose через `StateFlow`. UseCase-ы формализуют бизнес-логику и делают её discoverable. Repository-паттерн абстрагирует источники данных - переключение между реальным API и mock-данными происходит за счёт подмены реализации без изменения ViewModel.

---

## 14. Модульность проекта

**Выбор:** Feature-based модульность (15+ Gradle-модулей)  
**Альтернатива:** Монолитный app-модуль

### Структура модулей

```
t-match/
├── app                        # DI wiring, навигация, точка входа
├── api_client                 # Сгенерированный API-клиент
├── core/
│   ├── domain                 # Модели, интерфейсы, use cases
│   ├── data                   # Реализации, Room, API, Socket
│   ├── notifications          # FCM, push
│   └── testing                # Утилиты для тестов
├── designkit                  # UI-компоненты, тема, токены
├── navigation                 # Routes, NavigationState
└── feature/
    ├── onboarding             # Онбординг
    ├── auth/login             # Логин
    ├── auth/register          # Регистрация
    ├── form                   # Анкета профиля
    ├── matching               # Свайп-матчинг
    ├── chats/chatlist         # Список чатов
    ├── chats/chat             # Чат
    ├── profile                # Профиль
    ├── meetup-verify          # Верификация встреч
    └── debug-panel            # Дебаг-панель
```

### Преимущества

| Критерий | Модульная архитектура | Монолит |
|---|---|---|
| Инкрементальная сборка | Пересобирается только изменённый модуль | Пересобирается весь проект |
| Параллельная сборка | Gradle собирает независимые модули параллельно | Одна очередь сборки |
| Изоляция зависимостей | Каждый модуль объявляет свои зависимости | Все зависимости в одном месте |
| Командная работа | Разработчики работают в разных модулях без merge-конфликтов | Частые конфликты |
| Чистота зависимостей | Feature не может обратиться к другому feature напрямую - только через domain | Любой класс доступен отовсюду |
| Build cache | Gradle cache эффективнее для мелких модулей | Менее эффективен |

### Граф зависимостей

```
feature/* → core:domain, core:data, designkit
app → feature/*, navigation, core/*
navigation → core:domain
designkit → (standalone)
api_client → (standalone, generated)
core:data → core:domain, api_client
```

**Почему модульная архитектура:** Параллельная сборка Gradle с 15+ модулями значительно ускоряет `./gradlew assembleDebug`. Инкрементальная сборка пересобирает только затронутые модули - при изменении UI матчинга пересобирается только `feature:matching`, а не весь проект. Изоляция зависимостей гарантирует, что feature-модули не могут создавать скрытые связи - коммуникация только через domain-интерфейсы. Type-safe project accessors (`projects.core.domain`) обеспечивают compile-time проверку зависимостей между модулями.

---

## Сводная таблица технологий

| Категория | Выбор | Версия | Ключевое преимущество |
|---|---|---|---|
| Язык | Kotlin | 2.3.20 | Null-safety, корутины, Compose |
| UI | Jetpack Compose | BOM 2026.03.00 | Декларативный UI, нативный state |
| DI | Koin | 4.2.0 | Быстрая сборка, DSL, KMP-ready |
| Network | Ktor | 3.4.1 | Kotlin-first, multiplatform |
| Serialization | kotlinx.serialization | 1.10.0 | Compile-time, без рефлексии |
| Database | Room | 2.8.4 | SQL-верификация, Flow, KSP |
| Images | Coil | 3.4.0 | Compose-native, корутины |
| Navigation | Navigation Compose | 2.9.7 | Type-safe routes |
| Realtime | Socket.IO | 2.1.2 | Auto-reconnect, events |
| Codegen | OpenAPI Generator | - | Единый контракт, автогенерация |
| Symbol Processing | KSP | 2.3.6 | 2x быстрее KAPT |
| Analytics | AppMetrica | 8.0.0 | ФЗ-152, бесплатный |
| Architecture | Clean + MVVM | - | Тестируемость, разделение слоёв |
| Modularization | Feature-based | 15+ модулей | Параллельная сборка, изоляция |
