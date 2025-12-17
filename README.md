# IDR Finance Aggregator - Spring Boot REST API

This project implements a Spring Boot REST API that aggregates financial data related to Indonesian Rupiah (IDR) from the public Frankfurter Exchange Rate API. It demonstrates clean code, advanced Spring concepts, thread-safe design, and architectural clarity, focusing on the Strategy Pattern, FactoryBean, and ApplicationRunner for data initialization.

## Table of Contents
1.  [Setup and Run Instructions](#setup-and-run-instructions)
2.  [Endpoint Usage](#endpoint-usage)
3.  [Personalization Note](#personalization-note)
4.  [Architectural Rationale](#architectural-rationale)

## 1. Setup and Run Instructions

### Prerequisites
*   Java 8 (or higher)
*   Maven 3.6+

### Build the Application
Navigate to the root directory of the project (`test_allobank_backend`) and run:
```bash
mvn clean install
```

### Run the Application
After building, you can run the application using:
```bash
mvn spring-boot:run
```
The application will start on `http://localhost:8080`.

## 2. Endpoint Usage

The API exposes a single endpoint: `GET /api/finance/data/{resourceType}`.
Replace `{resourceType}` with one of the following values: `latest_idr_rates`, `historical_idr_usd`, or `supported_currencies`.

### a. Get Latest IDR Rates with USD Buy Spread
This endpoint fetches the latest exchange rates relative to IDR and calculates a `USD_BuySpread_IDR` value based on a personalized spread factor.

**Request:**
```bash
curl -X GET http://localhost:8080/api/finance/data/latest_idr_rates
```

**Example Response:**
```json
{
  "base": "IDR",
  "date": "2024-01-05",
  "rates": {
    "USD": 0.000064,
    "EUR": 0.000058,
    "JPY": 0.0093
  },
  "USD_BuySpread_IDR": 15748.031496062992
}
```

### b. Get Historical IDR to USD Data
This endpoint fetches historical exchange rate data for IDR to USD for a specific period (2024-01-01 to 2024-01-05).

**Request:**
```bash
curl -X GET http://localhost:8080/api/finance/data/historical_idr_usd
```

**Example Response:**
```json
{
  "amount": 1.0,
  "base": "IDR",
  "start_date": "2024-01-01",
  "end_date": "2024-01-05",
  "rates": {
    "2024-01-05": {
      "USD": 0.000064
    },
    "2024-01-04": {
      "USD": 0.000064
    },
    "2024-01-03": {
      "USD": 0.000064
    },
    "2024-01-02": {
      "USD": 0.000064
    },
    "2024-01-01": {
      "USD": 0.000064
    }
  }
}
```

### c. Get Supported Currencies
This endpoint fetches a list of all currency symbols supported by the Frankfurter API.

**Request:**
```bash
curl -X GET http://localhost:8080/api/finance/data/supported_currencies
```

**Example Response:**
```json
{
  "AUD": "Australian Dollar",
  "BGN": "Bulgarian Lev",
  "BRL": "Brazilian Real",
  "CAD": "Canadian Dollar",
  "CHF": "Swiss Franc",
  "CNY": "Chinese Yuan",
  "CZK": "Czech Koruna",
  "DKK": "Danish Krone",
  "EUR": "Euro",
  "GBP": "British Pound",
  "HKD": "Hong Kong Dollar",
  "HRK": "Croatian Kuna",
  "HUF": "Hungarian Forint",
  "IDR": "Indonesian Rupiah",
  "ILS": "Israeli New Sheqel",
  "INR": "Indian Rupee",
  "ISK": "Icelandic Króna",
  "JPY": "Japanese Yen",
  "KRW": "South Korean Won",
  "MXN": "Mexican Peso",
  "MYR": "Malaysian Ringgit",
  "NOK": "Norwegian Krone",
  "NZD": "New Zealand Dollar",
  "PHP": "Philippine Peso",
  "PLN": "Polish Zloty",
  "RON": "Romanian Leu",
  "RUB": "Russian Ruble",
  "SEK": "Swedish Krona",
  "SGD": "Singapore Dollar",
  "THB": "Thai Baht",
  "TRY": "Turkish Lira",
  "USD": "United States Dollar",
  "ZAR": "South African Rand"
}
```

## 3. Personalization Note

The `USD_BuySpread_IDR` calculation is personalized using the GitHub username "rizki".

**GitHub Username:** `rizki`

**Spread Factor Calculation:**
1.  Lowercase username: `rizki`
2.  Sum of Unicode (ASCII) values: `r(114) + i(105) + z(122) + k(107) + i(105) = 553`
3.  Spread Factor = `(553 % 1000) / 100000.0 = 553 / 100000.0 = 0.00553`

**Example `USD_BuySpread_IDR` Calculation (assuming `Rate_USD` from API is `0.0000635`):**
`USD_BuySpread_IDR = (1 / 0.0000635) * (1 + 0.00553) = 15748.031496062992 * 1.00553 = 15835.09`

## 4. Architectural Rationale

### Polymorphism Justification (Strategy Pattern)
The Strategy Pattern was employed for handling the three distinct resource types (`latest_idr_rates`, `historical_idr_usd`, `supported_currencies`) instead of simpler conditional blocks (if/else or switch) in the service layer.

**Benefits:**
*   **Extensibility:** Adding a new resource type (e.g., `daily_average_rates`) requires only creating a new `IDRDataFetcher` implementation and registering it as a Spring component. No modifications are needed in the `FinanceController` or `FinanceDataService`, adhering to the Open/Closed Principle.
*   **Maintainability:** Each strategy is encapsulated in its own class, making the code easier to understand, test, and debug. Changes to one data fetching logic do not impact others.
*   **Readability:** The controller remains clean and focused on request handling, delegating the specific data fetching logic to the appropriate strategy via a map lookup. This avoids bloated conditional logic in the controller.

### Client Factory (FactoryBean)
A custom `FactoryBean<WebClient>` (`FrankfurterWebClientFactory`) was used to create and configure the `WebClient` instance for interacting with the Frankfurter API.

**Why preferable to a standard `@Bean` method:**
*   **Encapsulation of Client Creation Logic:** The `FactoryBean` centralizes the complex setup of the `WebClient`, including externalizing the base URL via `@Value` and potentially applying other configurations (timeouts, headers, error handling defaults) in one dedicated place.
*   **Decoupling:** It decouples the client creation from the main application configuration. If the client library or its configuration needs to change significantly, the impact is localized within the `FactoryBean`.
*   **Advanced Configuration:** For more complex client setups (e.g., involving proxies, custom codecs, or dynamic configurations), a `FactoryBean` provides a more structured and powerful mechanism than a simple `@Bean` method, which might become unwieldy.
*   **Clarity of Purpose:** It clearly signals that this component's primary role is to *produce* another object (the `WebClient`), rather than being a service itself.

### Startup Runner Choice (ApplicationRunner)
An `ApplicationRunner` (`FinanceDataInitializer`) was chosen for the initial data ingestion on application startup, fetching all three resources exactly once and storing them in an in-memory store.

**Why preferable to a `@PostConstruct` method:**
*   **Access to ApplicationArguments:** `ApplicationRunner` (and `CommandLineRunner`) provides access to `ApplicationArguments` (or `String[] args`), which can be useful for passing runtime arguments to control the initialization process (e.g., `java -jar app.jar --load-mock-data`). While not explicitly used here, it offers more flexibility.
*   **Order of Execution:** `ApplicationRunner`s are executed *after* the application context has been fully refreshed and all beans have been initialized. This ensures that all dependencies (like `WebClient` and `IDRDataFetcher` strategies) are fully ready and injected before any data fetching begins. A `@PostConstruct` method runs earlier in the bean lifecycle, potentially before all dependencies are completely wired, which could lead to issues in complex scenarios.
*   **Clear Separation of Concerns:** Using a dedicated `ApplicationRunner` clearly separates the application's startup logic (data loading) from the lifecycle of a specific bean. It makes the intent of "run this once the application is ready" very explicit.
*   **Error Handling:** If data fetching fails during startup, an `ApplicationRunner` can throw an exception, preventing the application from fully starting, which is often desirable for critical data. This provides a clear signal that the application is not in a healthy state.
