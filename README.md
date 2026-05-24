# Техническая документация приложения "Шёпот Таро"

## 1. Обзор приложения

**Шёпот Таро** — мобильное приложение для Android, предоставляющее пользователям возможность проводить виртуальные гадания на картах Таро. Приложение интегрируется с API GigaChat для генерации персонализированных предсказаний, поддерживает различные типы раскладов, сохраняет историю гаданий и включает систему достижений.

### Основные возможности

| Функция | Описание |
|---------|----------|
| Расклады Таро | Классический (3 карты), расклад на отношения (5 карт), карта дня (1 карта) |
| Кельтский крест | Расклад из 10 карт с позиционной интерпретацией |
| Генерация предсказаний | Интеграция с GigaChat API для создания предсказаний на основе выпавших карт |
| История гаданий | Сохранение и просмотр всех проведённых гаданий с использованием Room |
| Система достижений | Отслеживание прогресса и разблокировка достижений через SharedPreferences |
| Ежедневные уведомления | Автоматические уведомления с картой дня через AlarmManager |
| Анимации | Lottie-анимации, GIF-эффекты (дым, конфетти), анимации карт |

## 2. Архитектура приложения

### 2.1 Общая архитектура

Приложение построено на архитектуре MVC (Model-View-Controller) с элементами многопоточности для выполнения длительных операций.

```
┌─────────────────────────────────────────────────────────────┐
│                      Presentation Layer                      │
│  SplashActivity | MainActivity | CardRevealActivity |        │
│  HistoryActivity | NotificationReceiver                       │
├─────────────────────────────────────────────────────────────┤
│                       Business Layer                         │
│  AchievementsManager | DailyCardScheduler | GeminiHelper     │
├─────────────────────────────────────────────────────────────┤
│                        Data Layer                            │
│  TarotDatabase | HistoryDao | HistoryEntry | Converters      │
├─────────────────────────────────────────────────────────────┤
│                      External Services                       │
│  GigaChat API | AlarmManager | NotificationManager           │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 Многопоточная модель

| Компонент | Поток выполнения | Назначение |
|-----------|------------------|------------|
| `ExecutorService` (executor) | Фоновый поток | Операции с БД (сохранение/чтение истории) |
| `Handler` (mainHandler) | UI поток | Доставка результатов из фоновых потоков |
| `GeminiHelper.executor` | Фоновый поток | Сетевые запросы к GigaChat API |

## 3. Структура проекта

### 3.1 Пакетная структура

```
com.example.tarotwhisper/
├── AchievementsManager.java      # Управление достижениями
├── Card.java                      # Модель карты Таро
├── CardRevealActivity.java       # Экран расклада карт
├── Converters.java               # TypeConverter для Room (Date ↔ Long)
├── DailyCardScheduler.java       # Планировщик уведомлений
├── GeminiHelper.java             # Интеграция с GigaChat API
├── HistoryActivity.java          # Экран истории гаданий
├── HistoryDao.java               # DAO для работы с историей
├── HistoryEntry.java             # Entity для Room
├── MainActivity.java             # Главный экран с меню
├── NotificationReceiver.java     # BroadcastReceiver для уведомлений
├── SplashActivity.java           # Экран загрузки
├── TarotDatabase.java            # База данных Room
└── adapters/
    └── HistoryAdapter.java       # Adapter для RecyclerView истории
```

### 3.2 Ресурсы

| Директория | Содержимое |
|------------|------------|
| `res/layout/` | XML-файлы экранов (activity_main, activity_card_reveal и др.) |
| `res/drawable/` | Графические ресурсы, фоны, GIF (smoke.gif) |
| `res/raw/` | Lottie-анимации (stars.json) |
| `res/values/` | Стили, цвета, строки |
| `res/font/` | Шрифты (bender_black.ttf) |

## 4. Компоненты приложения

### 4.1 Активности (Activities)

| Класс | Файл разметки | Назначение |
|-------|---------------|------------|
| `SplashActivity` | `activity_splash.xml` | Отображает загрузочный экран с прогресс-баром, запускает MainActivity |
| `MainActivity` | `activity_main.xml` | Главное меню, ввод вопроса, навигация к раскладам и истории |
| `CardRevealActivity` | `activity_card_reveal.xml` | Процесс вытягивания карт, отображение предсказания |
| `HistoryActivity` | `activity_history.xml` | Отображение списка сохранённых гаданий |

### 4.2 База данных (Room)

**Класс:** `TarotDatabase.java`

| Элемент | Описание |
|---------|----------|
| Таблица | `history` |
| Entity | `HistoryEntry` (id, question, cardName, prediction, timestamp) |
| DAO | `HistoryDao` (insert, getAll, clearAll) |
| TypeConverter | `Converters` (преобразование Date ↔ Long) |

**Схема таблицы history:**

| Колонка | Тип | Описание |
|---------|-----|----------|
| id | INTEGER (PRIMARY KEY) | Автоинкрементный идентификатор |
| question | TEXT | Вопрос пользователя или название расклада |
| cardName | TEXT | Названия выпавших карт |
| prediction | TEXT | Текст предсказания |
| timestamp | DATE | Дата и время гадания |

### 4.3 Модели данных

```java
// Card.java - простая модель карты
public class Card {
    private String name;      // Название карты
    private String meaning;   // Значение карты
}

// HistoryEntry.java - Entity для Room
@Entity(tableName = "history")
public class HistoryEntry {
    @PrimaryKey(autoGenerate = true) public long id;
    public String question;
    public String cardName;
    public String prediction;
    public Date timestamp;
}
```

### 4.4 Адаптеры

**HistoryAdapter** — связывает `RecyclerView` в `HistoryActivity` с данными из `List<HistoryEntry>`. Использует layout `item_history.xml` для каждого элемента.

### 4.5 Утилиты и менеджеры

| Класс | Назначение | Ключевые методы |
|-------|------------|-----------------|
| `AchievementsManager` | Отслеживание и разблокировка достижений | `checkAndUnlock()`, `incrementReadings()`, `getReadingsCount()` |
| `DailyCardScheduler` | Планирование ежедневных уведомлений | `scheduleDailyNotification()`, `cancelNotification()` |
| `GeminiHelper` | Взаимодействие с GigaChat API | `generatePrediction()`, `getToken()`, `sendChatRequest()` |
| `Converters` | Преобразование типов для Room | `fromTimestamp()`, `dateToTimestamp()` |

## 5. API интеграция

### 5.1 GigaChat API

**Базовый URL:** `https://gigachat.devices.sberbank.ru`

**Процесс авторизации:**

```
1. POST /api/v2/oauth
   Headers: Authorization: Basic {Base64(CLIENT_ID:CLIENT_SECRET)}
            RqUID: {UUID}
   Body: scope=GIGACHAT_API_PERS
   
2. Ответ: { "access_token": "..." }
```

**Отправка запроса на предсказание:**

```
POST /api/v1/chat/completions
Headers: Authorization: Bearer {access_token}
         Content-Type: application/json
Body: {
    "model": "GigaChat",
    "messages": [{"role": "user", "content": "{prompt}"}],
    "temperature": 0.9,
    "max_tokens": 800
}
```

### 5.2 Параметры подключения

| Параметр | Значение |
|----------|----------|
| CLIENT_ID | `019cade7-f4c8-7e6a-ab02-d2fd0ce6faff` |
| CLIENT_SECRET | `14fa5665-5b27-451c-9dc8-3a542efb0889` |
| SSL | Отключена проверка сертификатов (для разработки) |

> ⚠️ **Внимание:** SSL verification отключён в `disableSSL()` — не использовать в production.

## 6. Типы раскладов

| Тип | Значение `spreadType` | Количество карт | Описание позиций |
|-----|----------------------|-----------------|------------------|
| Карта дня | 1 | 1 | Прошлое (1 карта) |
| Классический | 3 | 3 | Прошлое, Настоящее, Будущее |
| Отношения | 5 | 3 | (используется 3 карты) |
| Кельтский крест | 10 | 10 | 10 позиций с описанием |

### 6.1 Кельтский крест: позиции

| Позиция | Название |
|---------|----------|
| 1 | 🔴 Суть проблемы |
| 2 | ⚡ То, что перекрывает |
| 3 | 🌿 Основа (прошлое) |
| 4 | 🌙 То, что над головой |
| 5 | 💪 То, что под ногами |
| 6 | 📖 Прошлое (то, что уходит) |
| 7 | ✨ Будущее (то, что грядёт) |
| 8 | 😊 Надежды и страхи |
| 9 | 🔮 Итог |

### 6.2 Колода карт Таро

Встроенная колода содержит 22 старших аркана:

| ID | Название | Значение |
|----|----------|----------|
| card_00 | 0. Шут | Новое начало, спонтанность |
| card_01 | I. Маг | Сила воли, ресурсы |
| card_02 | II. Верховная Жрица | Интуиция, тайны |
| ... | ... | ... |
| card_21 | XXI. Мир | Завершение, награда |

**Специальная карта:** `card_joker` (Джокер) — выпадает каждое 10-е гадание, вызывает эффект конфетти.

## 7. Система достижений

| Достижение | Условие разблокировки | Сообщение |
|------------|----------------------|-----------|
| Новичок | ≥ 1 гадание | ✨ Вы совершили своё первое гадание! |
| Ворожея | ≥ 10 гаданий | 🔮 Вы уже опытная ворожея! 10 гаданий! |
| Оракул | ≥ 100 гаданий | 🌟 Вы достигли уровня Оракула! 100 гаданий! |
| Полуночница | Гадание между 00:00 и 04:00 | 🌙 Вы гадали в полночь! Таинственно... |

**Хранение:** `SharedPreferences` (файл "Achievements").

## 8. Уведомления

### 8.1 Настройка

| Параметр | Значение |
|----------|----------|
| Канал | `daily_channel` |
| Время | 09:00 ежедневно |
| Тип | `AlarmManager.RTC_WAKEUP` |

### 8.2 Flow уведомлений

```
DailyCardScheduler.scheduleDailyNotification()
    ↓
AlarmManager устанавливает повторяющийся таймер
    ↓
NotificationReceiver.onReceive()
    ↓
Случайный выбор карты из массива ["Звезда", "Солнце", "Луна", "Маг", "Колесница", "Шут", "Мир"]
    ↓
Отображение уведомления с PendingIntent на MainActivity
```

## 9. Анимации и эффекты

### 9.1 Типы анимаций

| Эффект | Компонент | Описание |
|--------|-----------|----------|
| Тряска колоды | `AnimationUtils.loadAnimation` | Анимация shake.xml |
| Вращение колоды | `RotateAnimation` | 360°, 2 повтора |
| Падение карт | `View.animate()` | Y: -500f → 0f, с BounceInterpolator |
| Свечение при нажатии | `ObjectAnimator` + `setBackgroundResource` | Золотая обводка, подъём elevation |
| Дымовой эффект | `GifImageView` | smoke.gif перед появлением первой карты |
| Конфетти | Динамическое создание View | 150 цветных элементов с анимацией |
| Звёздный дождь | Динамическое создание View | 50 звёзд с random интервалами |
| Фоновая анимация | `LottieAnimationView` | stars.json с alpha=0.3 |

### 9.2 Вибрация

При нажатии на карту: 30 мс вибрации (совместимость с API 26+).

## 10. Зависимости (Gradle)

```kotlin
dependencies {
    // UI компоненты
    implementation("pl.droidsonroids.gif:android-gif-drawable:1.2.28")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // Database
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
    
    // Animation
    implementation("com.airbnb.android:lottie:6.4.0")
}
```

## 11. Конфигурация сборки

```kotlin
android {
    namespace = "com.example.tarotwhisper"
    compileSdk = 34
    
    defaultConfig {
        applicationId = "com.example.tarotwhisper"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    
    buildFeatures {
        viewBinding = true
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}
```

## 12. Разрешения (Permissions)

| Разрешение | Назначение |
|------------|------------|
| `INTERNET` | Запросы к GigaChat API |
| `ACCESS_NETWORK_STATE` | Проверка сетевого подключения |
| `VIBRATE` | Тактильная отдача при нажатии на карты |
| `POST_NOTIFICATIONS` | Отображение уведомлений (Android 13+) |

## 13. Манифест (ключевые элементы)

```xml
<application
    android:usesCleartextTraffic="true"
    android:theme="@style/Theme.TarotWhisper">
    
    <receiver android:name=".NotificationReceiver" android:exported="true" />
    
    <activity android:name=".SplashActivity" android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>
    
    <activity android:name=".MainActivity" android:exported="false" />
    <activity android:name=".CardRevealActivity" android:exported="false" />
    <activity android:name=".HistoryActivity" android:exported="false" />
    
</application>
```

## 14. Intent-схемы навигации

### 14.1 MainActivity → CardRevealActivity

```java
Intent intent = new Intent(MainActivity.this, CardRevealActivity.class);
intent.putExtra("question", String);      // Вопрос или название расклада
intent.putExtra("spreadType", int);       // 1, 3, 5, 10
startActivity(intent);
```

### 14.2 Уведомление → MainActivity

```java
Intent appIntent = new Intent(context, MainActivity.class);
appIntent.putExtra("dailyCard", String);
appIntent.putExtra("fromNotification", true);
```

## 15. Обработка ошибок

| Компонент | Сценарий | Fallback-поведение |
|-----------|----------|--------------------|
| `GeminiHelper` | Ошибка авторизации GigaChat | Локальное предсказание на основе карт |
| `CardRevealActivity` | Отсутствие GIF-ресурса (smoke) | Пропуск дымового эффекта |
| `TarotDatabase` | Ошибка сохранения | Toast "Ошибка сохранения" |
| `CardRevealActivity` | Отсутствие изображения карты | Загрузка `card_back` |

### 15.1 Локальное предсказание (fallback)

При недоступности API используется шаблон:

```
✨ {cardsInfo}

Твой вопрос: "{question}".

Доверься своей интуиции — она подскажет правильный путь! 🌙✨
```