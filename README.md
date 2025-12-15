# Currency Exchange Service

Этот проект состоит из двух сервисов:

1. Сервис А (клиент) - отправляет запросы на получение курсов валют через WebClient
2. Сервис B (сервер) - рассчитывает курсы валют с использованием неоптимальной логики

## Структура проекта

```
currency-services/
├── service-a/                    # WebClient клиент (порт 8080)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/servicea/
│       │   ├── controller/CurrencyClientController.java
│       │   ├── service/CurrencyClientService.java
│       │   ├── config/WebClientConfig.java
│       │   ├── filter/WebClientLoggingFilter.java
│       │   ├── dto/CurrencyRequest.java
│       │   └── ServiceAApplication.java
│       └── resources/application.yml
│
├── service-b/                    # REST-сервис (порт 8081)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/serviceb/
│       │   ├── controller/CurrencyController.java
│       │   ├── service/CurrencyService.java
│       │   ├── utils/InefficientDataProcessor.java
│       │   ├── dto/CurrencyResponse.java
│       │   ├── dto/HistoricalData.java
│       │   └── ServiceBApplication.java
│       └── resources/
│           ├── application.yml
│           └── historical_currency_data.csv
│
└── README.md
```

## Требования

-   Java 21
-   Maven 3.8.6+
-   Spring Boot 3.2.0

## Запуск сервисов

### Сервис B (сервер - расчет курсов)

```bash
cd service-b
mvn spring-boot:run
```

Сервер будет доступен по адресу: http://localhost:8081

### Сервис A (клиент - WebClient)

```bash
cd service-a
mvn spring-boot:run
```

Клиент будет доступен по адресу: http://localhost:8080

## Пример использования

### Получение курса валют

```bash
# Через клиентский сервис (рекомендуется)
curl "http://localhost:8080/api/rate?from=USD&to=EUR"

# Прямой запрос к серверу
curl "http://localhost:8081/api/currency/rate?from=USD&to=EUR"
```

### Проверка здоровья сервисов

```bash
# Сервис A (клиент)
curl http://localhost:8080/api/health

# Сервис B (сервер)
curl http://localhost:8081/api/currency/health
```

### Получение доступных валют

```bash
curl "http://localhost:8080/api/rate?from=USD&to=EUR"
```

![example1](screenshots/example1.png)

### Комплексный анализ

```bash
curl "http://localhost:8080/api/simple-analysis?base=USD&currencies=EUR,GBP,JPY"
```

![example2](screenshots/example2.png)

## Пример ответа

```json
{
    "baseCurrency": "USD",
    "targetCurrency": "EUR",
    "currentRate": 1.052083,
    "predictedRate": 1.058,
    "volatility": 0.00282842712474619,
    "correlations": {
        "pearson": 0.85,
        "weighted": 0.765
    },
    "calculatedAt": "2025-12-15T22:31:05.615587555",
    "processingTimeMs": 3
}
```

## Особенности неоптимальной реализации (для профилирования)

### Сервис B (сервер):

-   **Чтение файла при каждом запросе**: Весь CSV файл читается в память для каждого запроса
-   **Парсинг через регулярные выражения**: Использование `Pattern + Matcher` вместо специализированных парсеров
-   **Вложенные циклы O(n²)**: Расчеты используют множественные вложенные циклы
-   **Дублирующие вычисления**: Одна и та же логика выполняется несколько раз
-   **Тяжелые BigDecimal операции**: Использование `BigDecimal` для всех математических операций
-   **Рефлексия и лишние преобразования**: Ненужные преобразования данных

### Сервис A (клиент):

-   **Множественные преобразования типов**: Избыточные операции с `Map<String, Object>`
-   **Дублирующие запросы**: При анализе нескольких валют отправляются отдельные запросы
