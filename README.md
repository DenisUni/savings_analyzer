
# 💰 Savings Analyzer

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build_Tool-C71A36?logo=apachemaven&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-3-003B57?logo=sqlite&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)
![License](https://img.shields.io/badge/license-not%20specified-lightgrey)

Savings Analyzer is a Java-based financial analysis application designed to help users organize income sources, analyze bank transactions, and plan savings allocations across predefined financial categories.

The application combines interactive CLI workflows, CSV-based transaction analysis, and relational data persistence using SQLite. It validates reported income against predefined income sources and calculates structured savings allocations based on configurable savings profiles and category percentages.

The project focuses on clean separation of responsibilities, database interaction, data validation, and practical application of object-oriented software design principles.

## 📑 Table of Contents

- [Key Features](#-key-features)
- [How It Works](#-how-it-works)
- [Technology Stack](#-technology-stack)
- [Architecture](#️-architecture)
- [Project Structure](#-project-structure)
- [Installation and Setup](#-installation-and-setup)
- [CSV Input Format](#-csv-input-format)
- [Usage](#️-usage)
- [Code Examples](#-code-examples)
- [Database Schema](#-database-schema)
- [Testing](#-testing)
- [Known Limitations](#️-known-limitations)
- [Future Improvements](#-future-improvements)
- [Technical Highlights](#-technical-highlights)

## ✨ Key Features

- **User Management:** Create user accounts and log in using a name and email address.
- **Multiple Savings Profiles:** Create and select savings profiles with individually configurable savings rates.
- **Income Management:** Create, display, and update income sources, including active and inactive status management.
- **Savings Categories:** Define named savings categories with individual allocation percentages and descriptions.
- **CSV Transaction Analysis:** Automatically discover and process exactly one CSV file.
- **Financial Aggregation:** Calculate:
  - Total income from positive transactions.
  - Total expenditure from negative transactions.
  - Net transaction balance from all transaction amounts.
- **Income Validation:** Compare CSV-based income against the combined amount of active predefined income sources.
- **Savings Distribution:** Calculate category allocations using the profile savings rate and individual category percentages.
- **SQLite Persistence:** Store users, savings profiles, income sources, and savings categories in a local relational database.
- **Layered Architecture:** Separate presentation, application, domain, and infrastructure responsibilities.
- **Application Logging:** Use Log4j 2 to record application events, warnings, and errors.
- **Terminal Interface:** Provide interactive menus and colored terminal output for improved usability.

## 🔄 How It Works

The application follows a structured workflow:

1. **User Authentication:** The user creates an account or logs in.
2. **Profile Configuration:** The user creates or selects a savings profile and defines a savings rate.
3. **Income Management:** The user creates income sources and determines which sources are active.
4. **Category Configuration:** The user defines savings categories and assigns individual allocation percentages.
5. **CSV Processing:** The application discovers and reads a single CSV transaction file.
6. **Income Validation:** The application compares the total of positive CSV transactions against the combined amount of active predefined income sources.
7. **Savings Calculation:** The application calculates the allocation for each savings category.
.

## 🧰 Technology Stack

| Technology | Version / Configuration | Purpose |
|---|---|---|
| Java | 25 | Main programming language and application runtime |
| Maven | Project build system | Dependency management and build lifecycle |
| SQLite | 3 | Local relational database |
| SQLite JDBC | 3.53.4.0 | Database connectivity |
| FastCSV | 4.4.1 | CSV parsing and transaction processing |
| Apache Log4j 2 | 2.25.3 | Application logging |
| JUnit 5 | 5.14.3 BOM | Unit and integration testing |

Additional Maven dependencies include Jackson and JetBrains Annotations.

## 🏗️ Architecture

The application follows a layered architecture inspired by separation-of-concerns principles.

This approach separates user interaction, application workflows, domain models, and infrastructure-related operations.

| Package | Responsibility |
|---|---|
| `org.presentation` | Interactive terminal menus and ANSI-formatted output |
| `org.application` | Application workflows, validation, calculations, and user/profile operations |
| `org.domain` | Domain models and UUID-based identity values |
| `org.infrastructure.database` | SQLite connection management, schema creation, and SQL operations |
| `org.infrastructure.csv` | CSV file discovery, parsing, and transaction aggregation |

This structure keeps database operations and file processing separate from the presentation layer while allowing application services to coordinate business logic and infrastructure components.


## 🚀 Installation and Setup

### Prerequisites

- JDK 25
- Apache Maven
- A terminal with ANSI color support

### Clone the Repository

```bash
git clone https://github.com/DenisUni/savings_analyzer.git
cd savings_analyzer
```

### Build the Project

Compile the application:

```bash
mvn clean compile
```

Run the test suite:

```bash
mvn test
```

### Run the Application

The project does not currently configure the Maven Exec or Shade plugin.

The application can therefore be started directly through an IDE such as IntelliJ IDEA.

**IntelliJ IDEA:**

1. Open the repository as a Maven project.
2. Configure JDK 25 in the project and module settings.
3. Allow Maven to import the project dependencies.
4. Navigate to `src/main/java/org/application/Main.java`.
5. Run the `main` method.

No environment variables or external database server are required.

The default SQLite database file is located at:

```text
src/main/java/org/infrastructure/database/database.db
```

Database tables are created automatically when a user is saved.

## 📊 CSV Input Format

Place exactly one `.csv` file in the following directory:

```text
src/main/resources/data/
```

The CSV reader expects a column named:

```text
Amount (EUR)
```

Example:

```csv
Date,Description,Amount (EUR)
2026-01-01,Salary,2500.00
2026-01-03,Rent,-850.00
2026-01-05,Groceries,-120.00
2026-01-10,Additional Income,300.00
```

The application interprets transaction amounts as follows:

- Positive values represent income.
- Negative values represent expenditure.
- The sum of all transaction amounts represents the net transaction balance.

**Note:** The CSV structure must contain the expected column name, and only one CSV file is supported per analysis.

## ▶️ Usage

When the application starts, it displays the following account options:

```text
[0] Create a new account
[1] Login
```

After authentication, the application guides the user through the following steps:

1. Create or select a savings profile.
2. Create, display, or update income sources.
3. Create or display savings categories.
4. Execute the CSV-based financial analysis.

### Example: Savings Profile

```text
Profile name:
Emergency Fund

Savings rate:
40
```

### Example: Savings Category

```text
Category name:
Emergency Reserve

Percentage:
60

Description:
Short-term financial buffer
```

### Example: Analysis Result

If the predefined income total and the CSV income total match within a tolerance of `0.001`, the application proceeds with the savings distribution calculation.

Otherwise, the application informs the user about the mismatch and prompts them to review their configured income sources.

## 💻 Code Examples

### Parameterized SQLite Operations

Database operations use JDBC prepared statements instead of concatenating user input into SQL queries.

This separates SQL instructions from parameter values and helps prevent SQL injection.

```java
String sql =
    "INSERT INTO IncomeSource" +
    "(income_id, save_id, id, name, amount, description, active)" +
    " VALUES (?,?,?,?,?,?,?)";

try (Connection conn = getConnection();
     PreparedStatement pstmt = conn.prepareStatement(sql)) {

    pstmt.setString(1, income_id);
    pstmt.setString(2, save_id);
    pstmt.setString(3, user_id);
    pstmt.setString(4, name);
    pstmt.setDouble(5, amount);
    pstmt.setString(6, description);
    pstmt.setBoolean(7, isActive);

    pstmt.executeUpdate();
}
```

### Savings Distribution

The application calculates individual category allocations by applying the profile savings rate and category percentage to the available calculation base.

```java
double result =
    total_saved
    * saveProfile.getSaving_rate()
    * savingsCategory.getPercent();
```

### CSV Transaction Aggregation

The application aggregates all transaction amounts and tracks positive and negative transactions separately.

```java
total_sum += amount;

if (amount > 0) {
    positiv_sum += amount;
} else {
    negativ_sum += amount;
}
```

## 🗄️ Database Schema

The application uses SQLite for local relational data persistence.

The database stores the following entities:

| Entity | Description |
|---|---|
| User | User account information |
| SaveProfile | Savings profiles and associated savings rates |
| IncomeSource | Configured income sources and their active status |
| SavingsCategory | Savings categories and allocation percentages |

The database layer uses JDBC for SQL execution and supports relational integrity through foreign keys and database constraints.

## 🧪 Testing

The project uses JUnit 5 for unit and integration testing.

The test suite covers database-related functionality and calculation behavior.

Run all tests using:

```bash
mvn test
```

## ⚠️ Known Limitations

The current implementation has several limitations:

- Only CSV files with the predefined column structure are supported.
- Only one CSV file can be processed per analysis.
- CSV files must be placed in the predefined resources directory.
- The application currently provides a command-line interface rather than a graphical user interface.
- Savings categories and their allocation percentages must be configured manually.
- The project does not currently provide an executable JAR through Maven packaging.

## 🚀 Future Improvements

Potential improvements for future versions include:

- Support for configurable CSV formats and additional bank statement formats.
- Automated detection and handling of recurring income.
- Historical financial analysis and reporting.
- Improved validation of savings allocation percentages.
- A graphical user interface or REST API.
- Additional savings allocation strategies.
- Executable JAR packaging and simplified application distribution.
- More comprehensive automated test coverage.

## 🎓 Technical Highlights

The project demonstrates the practical application of several software development concepts:

- **Software Architecture:** Separation of presentation, application, domain, and infrastructure responsibilities.
- **Object-Oriented Programming:** Domain modeling, encapsulation, and UUID-based entity identification.
- **Database Development:** Relational data modeling, SQLite integration, JDBC, prepared statements, and foreign key constraints.
- **Data Processing:** CSV parsing, transaction aggregation, and validation of independent financial data sources.
- **Business Logic:** Percentage-based savings calculations and configurable allocation strategies.
- **Testing:** Unit and integration testing with JUnit 5.
- **Logging:** Application-level logging and error handling with Log4j 2.
- **Build Management:** Dependency management and project configuration using Maven.
