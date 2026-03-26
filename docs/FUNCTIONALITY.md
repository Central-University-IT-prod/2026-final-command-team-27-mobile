# Описание функционала и завершенность пользовательских сценариев - T-Match

## 1. Описание функционала

### 1.1 Базовый функционал

| # | Функция | Описание | Связь с бэкендом | Статус |
|---|---------|----------|------------------|--------|
| 1 | Регистрация | Пользователь создает аккаунт по email + пароль. Данные валидируются на клиенте и сервере. При успехе выдается JWT-токен. | `POST /api/v1/auth/register` | Готово |
| 2 | Авторизация | Вход по email + пароль. Токен сохраняется в локальную сессию. При невалидных данных отображается ошибка. | `POST /api/v1/auth/login` | Готово |
| 3 | Заполнение анкеты | После регистрации пользователь заполняет профиль: имя, возраст, пол, город, био, фото, теги интересов. Доступные теги загружаются с сервера. | `GET /api/v1/profile/tags`, `POST /api/v1/profile/photo`, `POST /api/v1/profile/onboarding` | Готово |
| 4 | Просмотр рекомендаций (свайпы) | Карточки рекомендованных пользователей с фото, именем, возрастом, городом, био, тегами. Отображается совместимость (общие теги, пересечения по активностям, score). Свайп вправо - лайк, влево - пропуск. | `GET /api/v1/recommendations` | Готово |
| 5 | Реакция на анкету | Лайк или пропуск отправляется на сервер. При взаимном лайке создается матч. | `POST /api/v1/interactions` | Готово |
| 6 | Список матчей | Список всех активных матчей с аватаром, именем, последним сообщением, количеством непрочитанных. Поддерживает пагинацию. Обновляется в реальном времени через WebSocket. | `GET /api/v1/matches` + Socket.IO `chatListUpdate` | Готово |
| 7 | Чат | Переписка внутри матча. Отправка и получение сообщений в реальном времени. Индикатор набора текста, статусы прочтения, онлайн-статус партнера. Оффлайн-очередь отправки через Room. | `GET /api/v1/matches/{matchId}/messages`, `POST /api/v1/matches/{matchId}/messages` + Socket.IO (`sendMessage`, `newMessage`, `typing`, `markRead`, `partnerOnline/Offline`) | Готово |
| 8 | Профиль | Просмотр и редактирование своего профиля: фото, био, город, теги интересов. | `PATCH /api/v1/profile`, `POST /api/v1/profile/photo`, `GET /api/v1/profile/tags` | Готово |
| 9 | Разматчивание | Закрытие матча. Удаляет пару из списка, закрывает чат. | `POST /api/v1/matches/{matchId}/unmatch` + Socket.IO `matchClosed` | Готово |
| 10 | Жалоба и блокировка | Возможность пожаловаться на пользователя или заблокировать его из экрана матчинга или чата. | `POST /api/v1/reports`, `POST /api/v1/blocks` | Готово |
| 11 | Push-уведомления | FCM-токен регистрируется на сервере. Пуши приходят при новых сообщениях и матчах. | `PUT /api/v1/profile/fcm-token` | Готово |
| 12 | Выход из аккаунта | Очистка сессии, FCM-токена, отключение WebSocket. | Локально (очистка токена и сессии) | Готово |

### 1.2 Экстра-функционал

| # | Функция | Описание | Связь с бэкендом | Статус |
|---|---------|----------|------------------|--------|
| 1 | Огонек (стрик) | Счетчик дней подряд, когда пользователь просмотрел все предложенные анкеты. Отображается как бейдж с иконкой огня на экране матчинга. 4 цветовых уровня в зависимости от длины стрика (0-9, 10-19, 20-29, 30+). При продлении показывается анимация празднования. Есть информационный bottom sheet с описанием механики. | `GET /api/v1/profile/streak`, `POST /api/v1/profile/streak/increment` | Готово |
| 2 | Кэшбек за встречу | Система мотивации встреч в реальной жизни. После матча в чате появляется баннер с предложением кэшбека (процент и таймер обратного отсчета до 48 часов). Два типа: `FIRST_MEETUP` (первая встреча) и `REENGAGEMENT` (повторное вовлечение). Статусы: `AVAILABLE`, `CLAIMED`, `EXPIRED`. | `GET /api/v1/matches/{matchId}/cashback`, `POST /api/v1/matches/{matchId}/cashback/{offerId}/claim` | Готово |
| 3 | Bluetooth-верификация встречи | Подтверждение, что оба пользователя находятся рядом. Пользователи одновременно трясут телефоны, ShakeDetector (акселерометр, порог 12, длительность 1.5с) запускает BLE-сканирование и рекламу. UUID сервиса генерируется из matchId. При обнаружении партнера через BLE кэшбек подтверждается автоматически. Поддерживаются разрешения Bluetooth для Android 12+ и старых версий. | BLE-хэндшейк локальный, подтверждение через `POST /api/v1/matches/{matchId}/cashback/{offerId}/claim` | Готово |
| 4 | Назначение встречи | Один из участников матча предлагает встречу (дата, время, место на карте). Второй принимает, отклоняет или предлагает изменения. Статусы: `PENDING`, `ACCEPTED`, `DECLINED`, `CANCELLED`. Уведомления о встречах приходят через WebSocket. | `POST /api/v1/matches/{matchId}/meetups`, `GET /api/v1/matches/{matchId}/meetups/active`, `PATCH /api/v1/matches/{matchId}/meetups/{meetupId}` + Socket.IO (`meetupRequest`, `meetupUpdated`) | Готово |
| 5 | Айсбрейкер (подсказки для начала разговора) | При первом открытии чата, когда сообщений еще нет, отображаются подсказки-стартеры для разговора (`conversationStarters`). Подсказки генерируются на бэкенде на основе совместимости пользователей и приходят вместе с данными матча. | Данные приходят в составе `GET /api/v1/matches/{matchId}` (поле `conversationStarters`) | Готово |
| 6 | Совместимость | На карточке рекомендации отображается детальная совместимость: общие теги, уникальные теги профиля и рекомендации, пересечения по активностям, общий score. | Данные приходят в составе `GET /api/v1/recommendations` (поле `compatibility`) | Готово |
| 7 | Debug Panel | Переключение источника данных между `LIVE`, `MOCK` и `JSON_PRESET` для каждого домена. Позволяет тестировать UI без бэкенда, воспроизводить edge-case сценарии, просматривать логи. Доступен только в debug-сборках. | Локально (подмена репозиториев через `SwitchingRepository`) | Готово |
| 8 | Оффлайн-очередь сообщений | Сообщения, отправленные без сети, сохраняются в локальную базу Room и отправляются при восстановлении соединения. Пользователь видит статус доставки. | Локально (Room `OutgoingMessageDao`) + `POST /api/v1/matches/{matchId}/messages` при восстановлении сети | Готово |
| 9 | Индикатор "заинтересован в вас" | На карточке рекомендации отображается метка, если человек уже поставил вам лайк (`isInterestedInYou`). | Данные приходят в составе `GET /api/v1/recommendations` | Готово |

---

## 2. Пользовательские сценарии с привязкой к API

### Сценарий 1: Регистрация и заполнение анкеты

| Шаг | Действие пользователя | Экран | API-запрос | Ответ сервера |
|-----|----------------------|-------|------------|---------------|
| 1 | Нажимает "Зарегистрироваться" | Onboarding | - | - |
| 2 | Вводит email и пароль, нажимает "Создать аккаунт" | Register | `POST /api/v1/auth/register` body: `{ email, password }` | `200 { token, user { id, email } }` |
| 3 | Заполняет анкету: имя, дата рождения, пол | Form | - (локально) | - |
| 4 | Загружает фото | Form | `POST /api/v1/profile/photo` (multipart/form-data) | `200 { photoUrl }` |
| 5 | Выбирает теги интересов из списка | Form | `GET /api/v1/profile/tags` | `200 [{ id, name, category }]` |
| 6 | Нажимает "Готово" | Form | `POST /api/v1/profile/onboarding` body: `{ name, birthDate, gender, city, bio, tags }` | `200 { profile }` |

### Сценарий 2: Просмотр рекомендаций и лайк

| Шаг | Действие пользователя | Экран | API-запрос | Ответ сервера |
|-----|----------------------|-------|------------|---------------|
| 1 | Открывает приложение | Matching | `GET /api/v1/recommendations?limit=10` | `200 { recommendations: [{ profile, compatibility, isInterestedInYou }], remainingToday }` |
| 2 | Просматривает карточку: фото, имя, возраст, совместимость | Matching | - | - |
| 3 | Свайпает вправо (лайк) | Matching | `POST /api/v1/interactions` body: `{ targetUserId, action: "LIKE" }` | `200 { matched: true/false, matchId? }` |
| 4 | Свайпает влево (пропуск) | Matching | `POST /api/v1/interactions` body: `{ targetUserId, action: "SKIP" }` | `200 { matched: false }` |
| 5 | Просмотрел все анкеты за день | Matching | `POST /api/v1/profile/streak/increment` | `200 { count, completedToday: true }` |

### Сценарий 3: Общение в чате

| Шаг | Действие пользователя | Экран | API-запрос | Ответ сервера |
|-----|----------------------|-------|------------|---------------|
| 1 | Открывает список чатов | ChatList | `GET /api/v1/matches?status=ACTIVE&limit=20&offset=0` | `200 { matches: [{ id, profile, lastMessage, unreadCount }] }` |
| 2 | Нажимает на матч | Chat | `GET /api/v1/matches/{matchId}` | `200 { match: { id, profile, conversationStarters, ... } }` |
| 3 | - | Chat | `GET /api/v1/matches/{matchId}/messages?limit=50` | `200 { messages: [{ id, senderId, content, createdAt, readAt }] }` |
| 4 | - | Chat | Socket.IO emit `joinMatch { matchId }` | Socket.IO event `joinedMatch { matchId, partnerOnline }` |
| 5 | Видит подсказки айсбрейкера (если сообщений нет) | Chat | - (данные из шага 2, поле `conversationStarters`) | - |
| 6 | Набирает текст | Chat | Socket.IO emit `typing { matchId }` | Партнер получает `partnerTyping` |
| 7 | Отправляет сообщение | Chat | Socket.IO emit `sendMessage { matchId, content, idempotencyKey }` | Socket.IO event `newMessage { id, senderId, content, createdAt }` |
| 8 | Читает сообщения | Chat | Socket.IO emit `markRead { matchId }` | Партнер получает `messagesRead { matchId, readAt }` |
| 9 | Выходит из чата | Chat | Socket.IO emit `leaveMatch { matchId }` | - |

### Сценарий 4: Назначение встречи и получение кэшбека

| Шаг | Действие пользователя | Экран | API-запрос | Ответ сервера |
|-----|----------------------|-------|------------|---------------|
| 1 | Видит баннер кэшбека в чате | Chat | `GET /api/v1/matches/{matchId}/cashback` | `200 { id, matchId, type: "FIRST_MEETUP", percentage: 15, expiresAt, status: "AVAILABLE" }` |
| 2 | Нажимает "Назначить встречу" | Chat | `POST /api/v1/matches/{matchId}/meetups` body: `{ dateTime, latitude, longitude, placeName }` | `200 { meetup: { id, status: "PENDING", ... } }` |
| 3 | Партнер получает уведомление | - | Socket.IO event `meetupRequest { meetup }` | - |
| 4 | Партнер принимает встречу | - | `PATCH /api/v1/matches/{matchId}/meetups/{meetupId}` body: `{ action: "accept" }` | `200 { meetup: { status: "ACCEPTED" } }` |
| 5 | Оба пользователя нажимают "Получить кэшбек" | Chat | - | Переход на экран MeetupVerify |
| 6 | Трясут телефоны вместе | MeetupVerify | - (ShakeDetector: акселерометр, порог 12, 1.5с) | Состояние: Shaking -> Searching |
| 7 | BLE находит партнера по UUID из matchId | MeetupVerify | - (BLE scan/advertise, таймаут 10с) | Состояние: Claiming |
| 8 | Кэшбек подтверждается | MeetupVerify | `POST /api/v1/matches/{matchId}/cashback/{offerId}/claim` | `200 { status: "CLAIMED" }` |

### Сценарий 5: Просмотр и редактирование профиля

| Шаг | Действие пользователя | Экран | API-запрос | Ответ сервера |
|-----|----------------------|-------|------------|---------------|
| 1 | Открывает профиль | Profile | `PATCH /api/v1/profile` (пустое тело для загрузки) | `200 { profile: { name, age, gender, photoUrl, city, bio, tags } }` |
| 2 | Загружает доступные теги | Profile | `GET /api/v1/profile/tags` | `200 [{ id, name, category }]` |
| 3 | Меняет био и теги, нажимает "Сохранить" | Profile | `PATCH /api/v1/profile` body: `{ bio, tags }` | `200 { profile }` |
| 4 | Меняет фото | Profile | `POST /api/v1/profile/photo` (multipart/form-data) | `200 { photoUrl }` |

### Сценарий 6: Огонек (стрик)

| Шаг | Действие пользователя | Экран | API-запрос | Ответ сервера |
|-----|----------------------|-------|------------|---------------|
| 1 | Открывает экран матчинга | Matching | `GET /api/v1/profile/streak` | `200 { count: 5, completedToday: false }` |
| 2 | Видит бейдж огонька с числом 5 | Matching | - | - |
| 3 | Просматривает все анкеты за день | Matching | `POST /api/v1/profile/streak/increment` | `200 { count: 6, completedToday: true }` |
| 4 | Видит анимацию празднования "Стрик продолжается!" | Matching | - | - |
| 5 | Нажимает на бейдж огонька | Matching | - (открывает StreakInfoBottomSheet) | - |

### Сценарий 7: Жалоба на пользователя

| Шаг | Действие пользователя | Экран | API-запрос | Ответ сервера |
|-----|----------------------|-------|------------|---------------|
| 1 | Нажимает кнопку жалобы на карточке или в чате | Matching / Chat | - (открывает диалог выбора причины) | - |
| 2 | Выбирает причину и отправляет жалобу | Matching / Chat | `POST /api/v1/reports` body: `{ targetUserId, reason }` | `200` |
| 3 | (Опционально) Блокирует пользователя | Matching / Chat | `POST /api/v1/blocks` body: `{ targetUserId }` | `200` |

---

## 3. Полный реестр API-эндпоинтов

### REST API

| Метод | Эндпоинт | Операция | Используется в экранах |
|-------|----------|----------|----------------------|
| POST | `/api/v1/auth/register` | Регистрация | Register |
| POST | `/api/v1/auth/login` | Авторизация | Login |
| GET | `/api/v1/auth/me` | Текущий пользователь | Инициализация приложения |
| GET | `/api/v1/recommendations` | Получение рекомендаций | Matching |
| POST | `/api/v1/interactions` | Лайк / пропуск | Matching |
| GET | `/api/v1/matches` | Список матчей | ChatList |
| GET | `/api/v1/matches/{matchId}` | Детали матча | Chat |
| POST | `/api/v1/matches/{matchId}/unmatch` | Разматчивание | Chat |
| GET | `/api/v1/matches/{matchId}/messages` | История сообщений | Chat |
| POST | `/api/v1/matches/{matchId}/messages` | Отправка сообщения | Chat (HTTP fallback) |
| POST | `/api/v1/matches/{matchId}/meetups` | Создание встречи | Chat |
| GET | `/api/v1/matches/{matchId}/meetups/active` | Активная встреча | Chat |
| PATCH | `/api/v1/matches/{matchId}/meetups/{meetupId}` | Обновление встречи (accept/decline/cancel) | Chat |
| GET | `/api/v1/matches/{matchId}/cashback` | Предложение кэшбека | Chat |
| POST | `/api/v1/matches/{matchId}/cashback/{offerId}/claim` | Получение кэшбека | MeetupVerify |
| PATCH | `/api/v1/profile` | Обновление/загрузка профиля | Profile, Form |
| POST | `/api/v1/profile/photo` | Загрузка фото | Profile, Form |
| POST | `/api/v1/profile/onboarding` | Завершение онбординга | Form |
| GET | `/api/v1/profile/tags` | Доступные теги | Profile, Form |
| GET | `/api/v1/profile/streak` | Текущий стрик | Matching |
| POST | `/api/v1/profile/streak/increment` | Инкремент стрика | Matching |
| PUT | `/api/v1/profile/fcm-token` | Сохранение push-токена | Инициализация приложения |
| POST | `/api/v1/reports` | Жалоба | Matching, Chat |
| POST | `/api/v1/blocks` | Блокировка | Matching, Chat |
| GET | `/api/v1/health` | Проверка доступности | Debug Panel |

### WebSocket (Socket.IO, namespace `/chat`)

Аутентификация: JWT-токен в параметре `auth.token` при подключении.

**Клиент -> Сервер:**

| Событие | Payload | Описание |
|---------|---------|----------|
| `joinMatch` | `{ matchId }` | Вход в комнату матча |
| `leaveMatch` | `{ matchId }` | Выход из комнаты |
| `sendMessage` | `{ matchId, content, idempotencyKey }` | Отправка сообщения |
| `typing` | `{ matchId }` | Индикатор набора текста |
| `markRead` | `{ matchId }` | Пометка сообщений как прочитанных |

**Сервер -> Клиент:**

| Событие | Payload | Описание |
|---------|---------|----------|
| `newMessage` | `{ id, senderId, senderName, content, createdAt, readAt? }` | Новое сообщение |
| `partnerTyping` | `{ userId }` | Партнер набирает текст |
| `partnerOnline` | `{ userId }` | Партнер онлайн |
| `partnerOffline` | `{ userId }` | Партнер оффлайн |
| `messagesRead` | `{ matchId, readAt }` | Сообщения прочитаны партнером |
| `matchClosed` | `{ matchId, reason }` | Матч закрыт (reason: `UNMATCHED` / `BLOCKED`) |
| `chatListUpdate` | `{ matchId, lastMessage }` | Обновление списка чатов |
| `meetupRequest` | `{ meetup }` | Запрос на встречу |
| `meetupUpdated` | `{ meetup }` | Обновление статуса встречи |
| `joinedMatch` | `{ matchId, partnerOnline? }` | Подтверждение входа в комнату |
| `error` | `{ code, message }` | Ошибка (коды: `VALIDATION_ERROR`, `MATCH_NOT_FOUND`, `NOT_MATCH_PARTICIPANT`, `MATCH_CLOSED`, `INTERNAL_SERVER_ERROR`) |
