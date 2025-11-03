# Задания для классной работы - REST API с кешированием

## Общие требования ко всем заданиям:

1. Использовать `RestTemplate` для запросов к внешним API
2. Реализовать кеширование с помощью класса `SimpleCache`
3. Обрабатывать ошибки (try-catch)
4. Добавить логирование в консоль (System.out.println)
5. Использовать аннотации Jackson (@JsonProperty) для маппинга JSON
6. Создать endpoint для статистики кеша
7. Тестировать через Postman или браузер

---

## Задание 1: Weather Service (Базовый уровень)

### Описание:
Создать REST API для получения информации о погоде в городе с кешированием результатов.

### API для использования:
**OpenWeatherMap API**
- Регистрация: https://openweathermap.org/api
- Документация: https://openweathermap.org/current
- Бесплатный лимит: 60 запросов/минуту

### Endpoints которые нужно создать:

1. **GET /api/weather?city={cityName}**
   - Получить погоду в указанном городе
   - Пример: `/api/weather?city=London`

2. **GET /api/weather/cache/stats**
    - Показать статистику кеша (size,time live in item)

3. **POST /api/weather/cache/clear**
    - Очистить кеш

### URL для запроса к внешнему API:
```
https://api.openweathermap.org/data/2.5/weather?q={city}&appid={YOUR_API_KEY}&units=metric
```

### Параметры запроса:
- `q` - название города (обязательный)
- `appid` - ваш API ключ (обязательный)
- `units` - система измерения (metric/imperial)

### Модели для создания:

**WeatherApiResponse.java** - для получения данных от OpenWeatherMap:
```
Поля:
- name (String) - название города
- main (Main) - объект с основной информацией
  - temp (double) - температура
  - humidity (int) - влажность
  - pressure (int) - давление
- weather (List<Weather>) - массив с описанием погоды
  - description (String) - описание
  - icon (String) - код иконки
- wind (Wind) - информация о ветре
  - speed (double) - скорость ветра
```

**WeatherResponse.java** - для отправки клиенту:
```
Поля:
- city (String)
- temperature (double)
- description (String)
- humidity (int)
- windSpeed (double)
- icon (String)
```

### Параметры кеширования:
- **Ключ кеша:** `"weather_" + city.toLowerCase()`
- **TTL (время жизни):** 5 минут (300000 миллисекунд)
- **Причина TTL:** Погода меняется относительно часто

### Логика работы:
1. Получить параметр `city` из запроса
2. Проверить кеш по ключу `"weather_" + city.toLowerCase()`
3. Если в кеше есть - вернуть из кеша (вывести в консоль "Запрос из КЕША")
4. Если в кеше нет:
    - Сделать запрос к OpenWeatherMap API
    - Преобразовать WeatherApiResponse в WeatherResponse
    - Сохранить в кеш
    - Вывести в консоль "Запрос из API"
    - Вернуть результат
5. Обработать ошибки (неверный город, проблемы с API)

### Дополнительные задачи (по желанию):
- Добавить параметр `units` (metric/imperial)
- Добавить получение прогноза на 5 дней
- Добавить поддержку нескольких городов одновременно

---
## Задание 2: Country Info Service (Средний уровень)

### Описание:
Создать REST API для получения информации о странах с фильтрацией и кешированием.

### API для использования:
**REST Countries API**
- URL: https://restcountries.com/
- Документация: https://restcountries.com/
- Особенность: НЕ требует API ключа!

### Endpoints которые нужно создать:

1. **GET /api/countries/search?name={name}**
   - Поиск стран по названию
   - Пример: `/api/countries/search?name=germany`

2. **GET /api/countries/region/{region}**
   - Получить все страны региона
   - Пример: `/api/countries/region/europe`
   - Доступные регионы: africa, americas, asia, europe, oceania

3. **GET /api/countries/population?min={min}&max={max}**
   - Фильтр стран по населению
   - Пример: `/api/countries/population?min=10000000&max=50000000`

4. **GET /api/countries/cache/stats**
   - Статистика кеша

5. **POST /api/countries/cache/clear**
   - Очистить кеш

### URLs для запросов к внешнему API:
```
Поиск по имени:
https://restcountries.com/v3.1/name/{name}

По региону:
https://restcountries.com/v3.1/region/{region}

Все страны:
https://restcountries.com/v3.1/all
```

### Модели для создания:

**CountryApiResponse.java** - для получения от REST Countries (это массив):
```
Поля (вложенные объекты):
- name (Name)
  - common (String) - обычное название
  - official (String) - официальное название
- capital (List<String>) - столица(ы)
- population (long) - население
- area (double) - площадь в кв.км
- region (String) - регион (Europe, Asia, etc.)
- subregion (String) - субрегион
- languages (Map<String, String>) - языки
- flags (Flags)
  - png (String) - URL флага PNG
  - svg (String) - URL флага SVG
- currencies (Map<String, Currency>) - валюты
  - name (String)
  - symbol (String)
```

**CountryResponse.java** - упрощенный для клиента:
```
Поля:
- name (String)
- capital (String)
- population (long)
- area (double)
- region (String)
- languages (List<String>)
- flagUrl (String)
- currencies (List<String>)
```

**CountryListResponse.java** - список с метаданными:
```
Поля:
- countries (List<CountryResponse>)
- totalResults (int)
- filterApplied (String)
```

### Параметры кеширования:
- **Ключи кеша:**
   - Поиск по имени: `"country_name_" + name.toLowerCase()`
   - По региону: `"country_region_" + region.toLowerCase()`
   - Все страны: `"country_all"`
- **TTL (время жизни):** 30 минут (1800000 миллисекунд)
- **Причина TTL:** Данные о странах меняются очень редко

### Логика работы:

**Для поиска по имени:**
1. Проверить кеш
2. Если нет - запросить из API
3. Преобразовать массив CountryApiResponse в список CountryResponse
4. Сохранить в кеш
5. Вернуть результат

**Для фильтрации по населению:**
1. Получить ВСЕ страны (из кеша или API)
2. Применить фильтр: `population >= min && population <= max`
3. Вернуть отфильтрованный список

### Дополнительные задачи (по желанию):
- Добавить сортировку (по населению, площади, названию)
- Добавить пагинацию (page, size)
- Добавить поиск по языку
- Добавить поиск по валюте

---
## Задание 3: Crypto Price Tracker (Продвинутый уровень)

### Описание:
Создать REST API для отслеживания цен криптовалют с быстрым обновлением кеша.

### API для использования:
**CoinGecko API**
- Документация: https://www.coingecko.com/en/api/documentation
- Бесплатный лимит: 10-50 запросов/минуту
- НЕ требует API ключа!

### Endpoints которые нужно создать:

1. **GET /api/crypto/price?ids={bitcoin,ethereum}**
   - Получить текущие цены криптовалют
   - Можно несколько через запятую
   - Пример: `/api/crypto/price?ids=bitcoin,ethereum,cardano`

2. **GET /api/crypto/top?limit={limit}**
   - Топ криптовалют по рыночной капитализации
   - Пример: `/api/crypto/top?limit=10`

3. **GET /api/crypto/search?query={name}**
   - Поиск криптовалюты по названию
   - Пример: `/api/crypto/search?query=bitcoin`

4. **GET /api/crypto/compare?ids={bitcoin,ethereum}**
   - Сравнить несколько криптовалют
   - Показать разницу в ценах и изменениях

5. **GET /api/crypto/cache/stats**
   - Статистика кеша

6. **POST /api/crypto/cache/clear**
   - Очистить кеш

### URLs для запросов к внешнему API:
```
Список монет с ценами:
https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&ids={ids}

Топ монет:
https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&order=market_cap_desc&per_page={limit}&page=1

Поиск:
https://api.coingecko.com/api/v3/search?query={query}
```

### Модели для создания:

**CryptoApiResponse.java** - массив от CoinGecko:
```
Поля:
- id (String) - идентификатор (bitcoin)
- symbol (String) - символ (btc)
- name (String) - название (Bitcoin)
- image (String) - URL иконки
- current_price (double) - текущая цена в USD
- market_cap (long) - рыночная капитализация
- market_cap_rank (int) - ранг по капитализации
- price_change_24h (double) - изменение цены за 24ч в USD
- price_change_percentage_24h (double) - изменение в процентах
- high_24h (double) - максимум за 24ч
- low_24h (double) - минимум за 24ч
- total_volume (long) - объем торгов
```

**CryptoResponse.java** - упрощенный:
```
Поля:
- id (String)
- symbol (String)
- name (String)
- imageUrl (String)
- currentPrice (double)
- priceChange24h (double)
- priceChangePercentage24h (double)
- marketCap (long)
- marketCapRank (int)
```

**CryptoCompareResponse.java** - для сравнения:
```
Поля:
- cryptos (List<CryptoResponse>)
- comparison (String) - текстовое сравнение
- totalMarketCap (long) - общая капитализация
```

**CryptoSearchResponse.java** - результаты поиска:
```
Поля от API:
- coins (List<Coin>)
  - id (String)
  - name (String)
  - symbol (String)
  - market_cap_rank (int)
  - thumb (String) - маленькая иконка
```

### Параметры кеширования:
- **Ключи кеша:**
   - Цены: `"crypto_price_" + ids.toLowerCase()` (ids через запятую)
   - Топ: `"crypto_top_" + limit`
   - Поиск: `"crypto_search_" + query.toLowerCase()`
- **TTL (время жизни):** 2 минуты (120000 миллисекунд)
- **Причина TTL:** Цены криптовалют меняются очень быстро

### Логика работы:

**Для получения цен:**
1. Разделить ids по запятой
2. Создать ключ кеша из отсортированного списка ids
3. Проверить кеш
4. Если нет - запросить из API (передать ids через запятую)
5. Преобразовать в CryptoResponse
6. Сохранить в кеш
7. Вернуть

**Для сравнения:**
1. Получить данные по каждой монете
2. Создать текстовое сравнение:
   - Какая дороже
   - Какая больше выросла/упала за 24ч
   - Какая больше по капитализации
3. Вернуть CryptoCompareResponse

### Дополнительные задачи (по желанию):
- Добавить исторические данные (за неделю, месяц)
- Добавить конвертер (из BTC в ETH, например)
- Добавить алерты (если цена выше/ниже определенного значения)
- Добавить тренды (растет/падает)

---
## Задание 5: Random User Generator (Средний уровень)

### Описание:
Генератор случайных пользователей для тестирования (может использоваться для создания тестовых данных).

### API для использования:
**Random User Generator API**
- URL: https://randomuser.me/
- Документация: https://randomuser.me/documentation
- НЕ требует API ключа!
- Без лимитов!

### Endpoints которые нужно создать:

1. **GET /api/users/random?count={count}**
   - Получить случайных пользователей
   - Пример: `/api/users/random?count=10`

2. **GET /api/users/random/by-gender?gender={gender}&count={count}**
   - Получить пользователей определенного пола
   - gender: male или female
   - Пример: `/api/users/random/by-gender?gender=male&count=5`

3. **GET /api/users/random/by-nationality?nat={nationality}&count={count}**
   - Получить пользователей определенной национальности
   - nat: US, GB, FR, DE, etc.
   - Пример: `/api/users/random/by-nationality?nat=US&count=10`

4. **GET /api/users/cache/stats**
   - Статистика кеша

5. **POST /api/users/cache/clear**
   - Очистить кеш

### URLs для запросов к внешнему API:
```
Базовый:
https://randomuser.me/api/?results={count}

С полом:
https://randomuser.me/api/?results={count}&gender={gender}

С национальностью:
https://randomuser.me/api/?results={count}&nat={nat}

С несколькими параметрами:
https://randomuser.me/api/?results={count}&gender={gender}&nat={nat}
```

### Модели для создания:

**RandomUserApiResponse.java** - от Random User API:
```
Поля:
- results (List<User>) - массив пользователей
- info (Info)
  - seed (String)
  - results (int)
  - page (int)
  - version (String)

User (вложенные объекты):
- gender (String)
- name (Name)
  - title (String)
  - first (String)
  - last (String)
- location (Location)
  - street (Street)
    - number (int)
    - name (String)
  - city (String)
  - state (String)
  - country (String)
  - postcode (String)
- email (String)
- login (Login)
  - uuid (String)
  - username (String)
- dob (Dob)
  - date (String)
  - age (int)
- phone (String)
- cell (String)
- picture (Picture)
  - large (String)
  - medium (String)
  - thumbnail (String)
- nat (String)
```

**UserResponse.java** - упрощенный:
```
Поля:
- id (String) - uuid
- gender (String)
- fullName (String) - firstName + lastName
- email (String)
- username (String)
- age (int)
- phone (String)
- country (String)
- city (String)
- pictureUrl (String) - medium picture
- nationality (String)
```

**UserListResponse.java**:
```
Поля:
- users (List<UserResponse>)
- totalResults (int)
- filters (Map<String, String>) - примененные фильтры
```

### Параметры кеширования:
- **Ключи кеша:**
   - Обычный: `"users_random_" + count`
   - По полу: `"users_gender_" + gender + "_" + count`
   - По национальности: `"users_nat_" + nat + "_" + count`
   - Комбо: `"users_" + gender + "_" + nat + "_" + count`
- **TTL (время жизни):** 10 минут (600000 миллисекунд)
- **Причина TTL:** Данные случайные, можно кешировать ненадолго

### Логика работы:

**Для случайных пользователей:**
1. Получить параметр count (по умолчанию 10)
2. Проверить кеш
3. Если нет - запросить из API
4. Преобразовать каждого User в UserResponse:
   - fullName = name.first + " " + name.last
   - pictureUrl = picture.medium
   - и т.д.
5. Сохранить в кеш
6. Вернуть

**Для фильтрации:**
1. Построить URL с параметрами
2. Создать соответствующий ключ кеша
3. Остальное аналогично

### Дополнительные задачи (по желанию):
- Добавить фильтр по возрасту (минимальный/максимальный)
- Добавить постраничную навигацию
- Добавить выбор полей (включать только нужные поля)
- Сделать "сохранение" пользователей (в список)

---

## Чек-лист для выполнения задания

### Перед началом:
- [ ] Зарегистрироваться на сайте API (если требуется)
- [ ] Получить API ключ
- [ ] Протестировать API в браузере или Postman
- [ ] Изучить структуру JSON ответа

### Создание проекта:
- [ ] Создать классы моделей (ApiResponse, Response)
- [ ] Добавить @JsonProperty аннотации
- [ ] Создать/улучшить SimpleCache класс
- [ ] Создать Controller с @RestController
- [ ] Добавить @RequestMapping

### Реализация endpoint:
- [ ] Добавить метод с @GetMapping/@PostMapping
- [ ] Добавить параметры с @RequestParam
- [ ] Реализовать логику проверки кеша
- [ ] Реализовать запрос к внешнему API
- [ ] Добавить обработку ошибок (try-catch)
- [ ] Добавить логирование (System.out.println)
- [ ] Сохранить результат в кеш
- [ ] Вернуть ResponseEntity

### Тестирование:
- [ ] Запустить приложение
- [ ] Протестировать первый запрос (должен идти в API)
- [ ] Протестировать второй запрос (должен идти из кеша)
- [ ] Проверить статистику кеша
- [ ] Протестировать очистку кеша
- [ ] Протестировать с разными параметрами
- [ ] Проверить обработку ошибок (неверные параметры)

### Дополнительно:
- [ ] Добавить валидацию параметров
- [ ] Улучшить обработку ошибок
- [ ] Добавить больше endpoint'ов
- [ ] Реализовать дополнительные задачи

