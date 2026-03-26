# QMoney - Stock Portfolio Management

QMoney is a Stock Portfolio Management application that helps users track their investment performance. It provides features to analyze stock trades, fetch historical data using the Tiingo API, and calculate returns on investments.

## Table of Contents
- [Features](#features)
- [Project Journey](#project-journey)
- [Technologies Used](#technologies-used)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Setup](#setup)
  - [Running the Application](#running-the-application)
- [API Configuration](#api-configuration)
- [Project Structure](#project-structure)

## Features
- **Trade Analysis**: Reads portfolio trade data from JSON files.
- **Real-time & Historical Data**: Integrates with the Tiingo REST API to fetch stock quotes.
- **Performance Metrics**: Calculates total returns and annualized returns for portfolios.
- **Refactored Architecture**: Implements modern design patterns like Factory and Interface-based design for scalability.
- **Concurrency**: Optimized API calls using parallel processing for faster execution.

## Project Journey
The project was developed in stages, each focusing on a specific software engineering concept:
1. **JSON Parsing**: Resolving files from resources and using Jackson's `ObjectMapper`.
2. **REST API Integration**: Fetching and processing data from Tiingo using `RestTemplate`.
3. **Calculations**: Implementing financial formulas for annualized returns.
4. **Design Patterns**: Refactoring code to use Interfaces and the Factory pattern.
5. **Gradle**: Managing dependencies and exporting the project as a JAR.
6. **Testing & Mocking**: Using Mockito to write unit tests and mock external services.
7. **Exception Handling**: Implementing robust error handling strategies.
8. **Concurrency**: Enhancing performance by making API calls in parallel.

## Technologies Used
- **Language**: Java
- **Build Tool**: Gradle
- **Libraries**: 
  - Spring (RestTemplate)
  - Jackson (JSON Parsing)
  - Mockito (Testing)
  - JUnit (Testing)
  - Log4j (Logging)

## Getting Started

### Prerequisites
- Java 11 or higher
- Gradle 6.x or higher

### Setup
1. Clone the repository:
   ```bash
   git clone <repository-url>
   ```
2. Navigate to the project directory:
   ```bash
   cd ritamsamanta0-ME_QMONEY_V2-master
   ```

### Running the Application
To build and run the application using Gradle:
```bash
./gradlew build
./gradlew run --args="trades.json 2019-12-12"
```

## API Configuration
This project uses the **Tiingo API** for stock data.
- Register at [Tiingo](https://api.tiingo.com/) to get your API Token.
- Current token is configured in `PortfolioManagerApplication.java`. For production, it is recommended to use environment variables.

## Project Structure
```text
.
├── build.gradle          # Root build configuration
├── gradlew               # Gradle wrapper script
├── qmoney/               # Main module directory
│   ├── src/main/java/    # Source code
│   └── src/test/java/    # Unit tests
└── module-agenda.txt     # Project development milestones
```
