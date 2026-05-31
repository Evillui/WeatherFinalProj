Бузанов Никита Вячеславович ПИКД Б9123-09.03.03 6 подгруппа

API: https://api.open-meteo.com - прогноз погоды

1) Что именно было добавлено в финальной работе

    Были добавлены:
    - пользовательские настройки через DataStore
    - экран Recent с историей недавно открытых городов
    - экран Saved Places для сохранённых городов
    - локальный кэш погоды в Room
    - объединение сохранённых мест и погодного кэша
    - фоновое обновление кэша через WorkManager
    - реактивная логика на Flow / StateFlow / SharedFlow
    - новые unit, integration и UI tests

2) Какие новые пользовательские данные появились

    В приложении появились новые локально сохраняемые пользовательские данные
    1. Настройки приложения
        Создан отдельный слой настроек:
        - AppSettings
        - SettingsRepository
        - SettingsViewModel
        - SettingsScreen

        Пользователь может сохранять:
        - единицу температуры: Celsius / Fahrenheit
        - тему приложения: System / Light / Dark
        - отображение ветра на экране деталей: Show wind
        - стартовую вкладку: All / Favorites / Recent / Saved
        - TTL кэша: 1h / 3h / 6h
        - фоновое обновление: Background refresh

    2. История недавно открытых городов
        Добавлены:
        - RecentLocationEntity
        - RecentLocationDao
        - RecentViewModel
        - RecentScreen

        При открытии деталей города он автоматически сохраняется в history recent

    3. Сохранённые места
        Расширена логика сохранённых городов:
        - SavedPlace
        - SavedPlacesViewModel
        - SavedPlacesScreen

        Для сохранённых мест появились новые пользовательские данные:
        - note - заметка пользователя;
        - isPinned - признак закрепления;
        - погодные данные из локального кэша

    4. Локальный кэш погоды
        Добавлены:
        - WeatherCacheEntity
        - WeatherCacheDao
        - мапперы для преобразования cache/model
        - методы репозитория для чтения, сохранения и очистки кэша


3) Какие новые сценарии реализованы

    В финальной работе появились новые пользовательские сценарии

    1. Работа с настройками
        Пользователь может:
        - менять единицу температуры
        - менять тему приложения
        - включать и выключать отображение ветра
        - выбирать стартовую вкладку
        - изменять TTL кэша
        - включать и выключать background refresh

    2. Работа с recent
        После открытия деталей города:
        - город попадает в recent
        - recent автоматически отображается на отдельном экране
        - историю можно очистить

    3. Работа с saved places
        Поддерживаются:
        - просмотр сохранённых городов
        - удаление сохранённого города
        - закрепление города
        - добавление и изменение заметки
        - открытие деталей города из списка сохранённых

    4. Offline-first сценарий
        После успешной загрузки детали погоды сохраняются в Room.  
        Если сеть недоступна, репозиторий пытается вернуть данные из локального кэша, а не сразу завершаться ошибкой.

    5. Saved Places + cache
        Сохранённые места теперь собираются из:
        - данных favorite_locations
        - данных weather_cache

        Для этого в репозитории используется combine
        В результате для сохранённого города можно видеть:
        - последнее закэшированное значение температуры
        - weather code
        - время последнего обновления кэша

    6. Навигационные сценарии
        Обновлены и доработаны:
        - WeatherListScreen
        - WeatherDetailScreen
        - RecentScreen
        - SavedPlacesScreen
        - SettingsScreen

        Поддерживаются сценарии:
        - поиск городов
        - просмотр деталей
        - переход в recent
        - переход в saved places
        - изменение настроек
        - корректный возврат назад даже если экран выбран стартовым


4) Как устроена offline-first часть

    Offline-first логика реализована через сочетание Room + Repository + cache fallback

    1. Как работает
        - При успешной загрузке деталей погоды данные сохраняются в локальный кэш
        - Для сохранённых городов репозиторий может брать уже имеющийся кэш
        - При ошибке сети сначала выполняется попытка вернуть закэшированные данные
        - История recent и сохранённые места также лежат локально и не пропадают после перезапуска
        - Срок жизни кэша зависит от настройки Cache TTL

    2. Зачем это было сделано
        Это нужно для того, чтобы:
        - приложение не зависело полностью от сети
        - пользователь мог повторно открыть сохранённые данные
        - saved places показывали не только название города, но и полезную закэшированную информацию

5) Где и зачем используется фоновая обработка

    Фоновая обработка реализована через WorkManager
    Добавлены:
    - RefreshWeatherCacheWorker
    - RefreshWorkScheduler
    - интерфейс RefreshScheduler

    1. Что делает background task
        Если включён Background refresh, приложение планирует фоновую задачу, которая:
        - обновляет кэш погоды для сохранённых городов
        - очищает устаревший кэш по TTL

    2. Зачем
    Это было сделано для того, чтобы:
    - поддерживать более свежие данные в saved places
    - уменьшить зависимость от ручного открытия каждого города
    - сделать offline-first часть полезнее, потому что в кэше остаются более актуальные данные


6) Где и как используется реактивная логика

    1. В приложении используются независимые источники данных и событий:
        1. поисковый запрос пользователя
        2. выбранный режим списка (All / Favorites)
        3. данные из Room (favorites, recent, cache)
        4. настройки из DataStore
        5. действия пользователя (refresh, retry, open detail, toggle favorite)

    2. Что реализовано с помощью Flow
        - поиск по мере ввода
        - фильтрация и переключение режима списка
        - автоматическое обновление UI при изменении данных Room
        - автоматическое влияние настроек на UI
        - реактивное объединение нескольких потоков в состояние экрана


7) Какие тесты были написаны

    1. Unit tests
        Проверяют ViewModel и бизнес-логику:
        - WeatherViewModelTest
        - WeatherNonTrivialTest
        - RecentViewModelTest
        - SavedPlacesViewModelTest
        - SettingsViewModelTest

        Покрывают:
        - начальное состояние
        - успешный поиск
        - ошибку поиска
        - retry
        - empty state
        - короткий запрос без лишнего вызова repository
        - открытие detail
        - recent
        - saved places
        - settings

    2. Integration tests
        Проверяют совместную работу Room, repository и cache:
        - WeatherRepositoryIntegrationTest
        - SavedPlacesWithCacheIntegrationTest
        - WeatherRepositoryCacheFallbackIntegrationTest

        Покрывают:
        - сохранение избранного
        - получение saved places вместе с кэшированными погодными данными
        - fallback на кэш при ошибке сети

    3. UI / Compose tests
    Проверяют отображение экранов:
    - WeatherListLoadedStateIntegrationTest
    - WeatherDetailWindVisibilityIntegrationTest

    Покрывают:
    - отображение найденного города
    - влияние настройки Show wind на экран деталей

8) Итог

    В результате приложение погоды было расширено до:
    - пользовательскими настройками
    - recent history
    - saved places
    - заметками и закреплением
    - локальным кэшем погоды
    - offline-first поведением
    - фоновой обработкой
    - реактивной логикой
    - тесты

9) Скриншоты: 
    - Список сохраненных мест с подписями: https://github.com/Evillui/WeatherFinalProj/blob/hihihahabranch/%D0%A1%D0%BF%D0%B8%D1%81%D0%BE%D0%BA%20%D1%81%D0%BE%D1%85%D1%80%D0%B0%D0%BD%D0%B5%D0%BD%D0%BD%D1%8B%D1%85%20%D0%BC%D0%B5%D1%81%D1%82%20%D1%81%20%D0%BF%D0%BE%D0%B4%D0%BF%D0%B8%D1%81%D1%8F%D0%BC%D0%B8.png
    - Список избранных: https://github.com/Evillui/WeatherFinalProj/blob/hihihahabranch/%D0%A1%D0%BF%D0%B8%D1%81%D0%BE%D0%BA%20%D0%B8%D0%B7%D0%B1%D1%80%D0%B0%D0%BD%D0%BD%D1%8B%D1%85.png
    - Поиск: https://github.com/Evillui/WeatherFinalProj/blob/hihihahabranch/%D0%9F%D0%BE%D0%B8%D1%81%D0%BA.png
    - Нет интернета: https://github.com/Evillui/WeatherFinalProj/blob/hihihahabranch/%D0%9D%D0%B5%D1%82%20%D0%B8%D0%BD%D1%82%D0%B5%D1%80%D0%BD%D0%B5%D1%82%D0%B0.png
    - Настройки: https://github.com/Evillui/WeatherFinalProj/blob/hihihahabranch/%D0%9D%D0%B0%D1%81%D1%82%D1%80%D0%BE%D0%B9%D0%BA%D0%B8%20%D0%BF%D1%80%D0%B8%D0%BB%D0%BE%D0%B6%D0%B5%D0%BD%D0%B8%D1%8F.png
    - История просмотра: https://github.com/Evillui/WeatherFinalProj/blob/hihihahabranch/%D0%98%D1%81%D1%82%D0%BE%D1%80%D0%B8%D1%8F%20%D0%BF%D1%80%D0%BE%D1%81%D0%BC%D0%BE%D1%82%D1%80%D0%B0.png
    - Детали с ветром: https://github.com/Evillui/WeatherFinalProj/blob/hihihahabranch/%D0%94%D0%B5%D1%82%D0%B0%D0%BB%D0%B8%20%D1%81%20%D0%B2%D0%B5%D1%82%D1%80%D0%BE%D0%BC.png
    - Без ветра с другой темой: https://github.com/Evillui/WeatherFinalProj/blob/hihihahabranch/%D0%91%D0%B5%D0%B7%20%D0%B2%D0%B5%D1%82%D1%80%D0%B0%20%D1%81%20%D0%B4%D1%80%D1%83%D0%B3%D0%BE%D0%B9%20%D1%82%D0%B5%D0%BC%D0%BE%D0%B9.png
