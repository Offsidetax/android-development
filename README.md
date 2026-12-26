# Playlist Maker

Учебное Android-приложение на Kotlin и Jetpack Compose, сделанное в рамках курса (промежуточный этап, спринт 6). Приложение позволяет искать треки из тестового списка, открывать экран с базовой информацией о треке и переходить в настройки.

## Что сделано

### Главный экран (`MainScreen`)
- Верхняя панель с названием приложения и меню из четырёх пунктов: «Поиск», «Плейлисты», «Избранное», «Настройки».
- Кнопки «Поиск» и «Настройки» открывают соответствующие экраны.
- Кнопки «Плейлисты» и «Избранное» пока работают как заглушки и показывают `Toast`.

### Экран поиска (`SearchScreen`)
- Верхняя панель со стрелкой «Назад» и заголовком.
- Поле ввода с иконкой лупы, кнопкой очистки и запуском поиска с клавиатуры (`ImeAction.Search`).
- Отображение списка треков через `LazyColumn` (иконка-заглушка `ic_music`, название, исполнитель, длительность и стрелка перехода).
- Обработка состояний экрана через `sealed class SearchState`:
  - `Initial` — пустой экран до начала поиска;
  - `Searching` — индикатор загрузки `CircularProgressIndicator`;
  - `Success` — найденные треки или сообщение «Ничего не нашлось», если список пуст;
  - `Fail` — сообщение об ошибке.
- Поиск работает по локальному списку треков в `TracksRepositoryImpl` с имитацией задержки 3 секунды (`delay`).
- Кнопка очистки очищает поле, отменяет текущий запрос и сбрасывает состояние экрана.
- Введённый текст сохраняется при повороте экрана через `rememberSaveable`, состояние поиска хранится в `SearchViewModel`.

### Экран деталей трека (`DetailsScreen`)
- Открывается по нажатию на трек в списке результатов поиска.
- При переходе передаётся `trackId`, а сам трек берётся из `SearchViewModel`.
- Пока реализован как простой экран с названием, исполнителем и длительностью трека.

### Экран настроек (`SettingsScreen`)
- Верхняя панель со стрелкой «Назад» и заголовком.
- Переключатель «Тёмная тема» (пока меняет только собственное состояние, тема всего приложения не переключается).
- Неявные `Intent` для кнопок действий (с обработкой `ActivityNotFoundException` и выводом `Toast`, если подходящее приложение не установлено):
  - «Поделиться приложением» (`ACTION_SEND`);
  - «Написать разработчикам» (`ACTION_SENDTO`, `mailto:`);
  - «Пользовательское соглашение» (`ACTION_VIEW`, ссылка открывается в браузере).

## Стек и архитектура

- **Язык:** Kotlin
- **UI:** Jetpack Compose, Material 3
- **Подход:** Single Activity (`MainActivity`)
- **Навигация:** Navigation Compose (`NavHost` в `PlaylistHost.kt`, экраны `MAIN`, `SEARCH`, `SETTINGS`, `DETAILS/{trackId}`)
- **Архитектура:** MVVM + разделение на слои `data`, `domain`, `ui`
- **Состояние и асинхронность:** `ViewModel`, `viewModelScope`, Kotlin Coroutines, `MutableStateFlow` / `StateFlow`, `collectAsState()`
- **DI:** Koin (инициализация в `MyApplication.kt`, модули `repositoryModule` и `viewModelModule`, получение `SearchViewModel` через `by viewModel()` вместо ручной сборки через `Creator` и фабрику)
- **Ресурсы:** строки и данные для `Intent` вынесены в `res/values/strings.xml`, векторные иконки лежат в `res/drawable/`

## Структура проекта

```text
app/src/main/java/com/example/playlistmaker/
├── data/
│   ├── di/
│   │   └── RepositoryModule.kt
│   ├── dto/
│   │   ├── BaseResponse.kt
│   │   ├── TrackDto.kt
│   │   ├── TracksSearchRequest.kt
│   │   └── TracksSearchResponse.kt
│   ├── network/
│   │   ├── RetrofitNetworkClient.kt
│   │   └── TracksRepositoryImpl.kt
│   └── NetworkClient.kt
├── domain/
│   ├── api/
│   │   ├── TrackSearchInteractor.kt      # пока не используется
│   │   └── TracksRepository.kt
│   ├── impl/
│   │   └── TrackSearchInteractorImpl.kt  # пока не используется
│   └── model/
│       └── Track.kt
├── ui/
│   ├── activity/
│   │   └── MainActivity.kt
│   ├── main/
│   │   └── MainScreen.kt
│   ├── navigation/
│   │   └── PlaylistHost.kt
│   ├── search/
│   │   ├── DetailsScreen.kt
│   │   └── SearchScreen.kt
│   ├── setting/
│   │   └── SettingsScreen.kt
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── view_model/
│       ├── SearchState.kt
│       └── SearchViewModel.kt
└── MyApplication.kt
```

## Что пока не реализовано

- Реальная работа с сетью и сервером (`RetrofitNetworkClient` сейчас возвращает пустой ответ, поиск идёт по локальному списку треков).
- Экраны «Плейлисты» и «Избранное».
- Полноценный экран трека с обложкой и плеером.
- Применение и сохранение тёмной темы.
- История поиска.

## Скриншоты

| Главный экран | Поиск (результаты) | Поиск (ничего не нашлось) | Настройки |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/main.png" alt="Главный экран" width="200" /> | <img src="screenshots/search_results.png" alt="Поиск" width="200" /> | <img src="screenshots/search_empty.png" alt="Ничего не нашлось" width="200" /> | <img src="screenshots/settings.png" alt="Настройки" width="200" /> |

## Как запустить

1. Склонировать репозиторий и открыть проект в Android Studio.
2. Дождаться завершения Gradle Sync.
3. Выбрать эмулятор или подключённое Android-устройство.
4. Запустить конфигурацию `app` (кнопка Run).