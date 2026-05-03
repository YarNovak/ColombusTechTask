# Weather Temperature Service (AWS Lambda)

A maintainable AWS Lambda service that retrieves real-time weather information and classifies temperature conditions based on a city provided via HTTP request parameters.

This project demonstrates object-oriented design principles, separation of concerns, external API integration, and AWS Lambda deployment.

---

## 🚀 Features

- Fetches real-time weather data for any city
- Uses Open-Meteo API as the external weather provider
- Classifies temperatures into predefined categories:
    - Freezing
    - Cold
    - Mild
    - Warm
    - Hot
- Supports HTTP invocation via AWS Lambda Function URL
- Handles invalid city input with proper error responses
- Designed for unit testing without calling external APIs

---

## 🧰 Tech Stack

- Java 21
- AWS Lambda
- AWS Lambda Function URL
- Open-Meteo API
- Jackson
- Maven

---

## 📐 Architecture Overview

The application follows separation of responsibilities to improve maintainability and testability.

```text
Client Request
      |
      v
AWS Lambda Function URL
      |
      v
WeatherRequestHandler
      |
      +-------------------------------+
      |                               |
      v                               v
WeatherOperator              CalculateWeatherService
      |
      v
OpenMeteoOperator
      |
      v
Open-Meteo API
```

---

## 🛠 Project Structure

```text
src/main/java/weather
├── DTO
│   ├── WeatherDTO.java
│   └── WeatherType.java
├── exceptions
│   ├── CityNotFoundException.java
│   └── OperatorException.java
├── handler
│   └── WeatherRequestHandler.java
├── operator
│   ├── WeatherOperator.java
│   └── OpenMeteOperator.java
└── service
    └── CalculateWeatherService.java
```

---

## 💡 Design Decisions

### 1. Handler Layer (`WeatherRequestHandler`)

Responsible only for:

- receiving API Gateway requests
- extracting input parameters
- orchestrating service execution
- returning HTTP responses

Contains no business logic.

This keeps the Lambda handler clean and focused.

---

### 2. External API Layer (`WeatherOperator`)

External API communication is isolated behind an interface.

Current implementation:

- `OpenMeteOperator`

Benefits:

- easy to replace the provider
- easier unit testing
- loose coupling

---

### 3. Business Logic Layer (`CalculateWeatherService`)

Responsible for:

- transforming raw data
- building response DTOs
- applying weather classification rules

This isolates business logic from infrastructure.

---

### 4. Temperature Classification (`WeatherType`)

Classification logic is centralized in the Enum:

| Temperature | Category |
|---|---|
| < 0°C | Freezing |
| 0–10°C | Cold |
| 10–20°C | Mild |
| 20–30°C | Warm |
| > 30°C | Hot |

Keeping rules inside the Enum makes them easy to maintain.

---

## 📘 API Contract

### Request

```http
GET /?city={cityName}
```

### Query Parameter

| Parameter | Required | Default |
|---|---|---|
| city | No | Wroclaw |

---

## ✅ Successful Response

Request:

```http
GET /?city=London
```

Response:

```json
{
  "city": "London",
  "temperature": 18.5,
  "type": "Mild"
}
```

Status Code:

```text
200 OK
```

---

## ❌ Error Responses

### City Not Found

Request:

```http
GET /?city=UnknownCity123
```

Response:

```json
{
  "error": "City not found: UnknownCity123"
}
```

Status Code:

```text
404 Not Found
```

---

### Internal Server Error

Response:

```json
{
  "error": "Internal Server Error"
}
```

Status Code:

```text
500 Internal Server Error
```

---

## ⚡ Quick Start

### Build project

```bash
mvn clean package
```

---

### Deploy to AWS Lambda

1. Create a new Lambda function (Java 21 runtime)
2. Upload the generated JAR file
3. Configure the handler:

```text
weather.handler.WeatherRequestHandler::handleRequest
```

4. Enable Lambda Function URL
5. Test using HTTP request

Example:

```bash
curl "https://your-lambda-url.amazonaws.com/?city=London"
```

---

## 🧪 Unit Testing Strategy

The application is designed for testability.

### Testing Business Logic

The temperature classification can be tested independently:

```java
assertEquals(FREEZING, WeatherType.calculateWeatherConditions(-5));
assertEquals(COLD, WeatherType.calculateWeatherConditions(5));
assertEquals(MILD, WeatherType.calculateWeatherConditions(15));
assertEquals(WARM, WeatherType.calculateWeatherConditions(25));
assertEquals(HOT, WeatherType.calculateWeatherConditions(35));
```

---

### Testing Handler Logic

The external API dependency can be mocked:

```java
when(weatherOperator.calculateTemperature("London"))
        .thenReturn(18.5);
```

This allows testing:

- successful responses
- city not found scenarios
- internal failures

without real API calls.

---

## 💭 Task 4: Design Reflection

### Support for Future Changes

The current design supports future extension through the `WeatherOperator` abstraction.

The Lambda handler depends on the `WeatherOperator` interface instead of a concrete implementation, which makes the system flexible when integrating additional weather providers.

For example, if a new provider such as AccuWeather needs to be introduced, a new implementation (`AccuWeatherOperator`) can be created without changing the business logic layer (`CalculateWeatherService`).

This follows the Open/Closed Principle, where the system is open for extension but closed for modification.

---

### Current Limitations

Although the current abstraction makes adding providers easier, the system still has some limitations.

The handler currently creates dependencies directly in its default constructor, which makes runtime provider switching less flexible. A Dependency Injection framework (or factory pattern) would improve this.

Additionally, the `WeatherOperator` interface is tightly focused on temperature retrieval only. If future requirements include humidity, wind speed, or weather forecasts, the interface may need redesign.

---

### Potential Improvements

Given more time, I would improve the system by adding:

- environment-based configuration for API endpoints and timeouts
- caching for frequently requested cities to reduce API calls
- retry and circuit breaker mechanisms for resilience
- dependency injection for easier provider management
- monitoring and structured logging for better observability

---

## 📐 Applied Design Principles

This solution follows:

- Single Responsibility Principle (SRP)
- Open/Closed Principle (OCP)
- Dependency Inversion Principle (DIP)
- Separation of Concerns (SoC)

---

## ⚠ Current Limitations

- No caching layer
- No retry mechanism
- No circuit breaker
- No rate limiting
- No advanced monitoring

---

## 📸 AWS Evidence

See `/docs` directory for:

- Lambda creation screenshot
- Lambda test execution screenshot
- Function URL configuration screenshot
- Sample requests for different cities

---

## 🌍 Public Endpoint

Lambda Function URL:

```text
[https://6ngrolc45doxybinuam4n3mmbi0tkidr.lambda-url.eu-north-1.on.aws/
```

Example:

```http
GET /?city=Wroclaw
```