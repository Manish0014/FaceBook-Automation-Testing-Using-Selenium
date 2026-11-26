
# Facebook Automation Testing Project

## Project Overview

This project is an automation testing framework developed using Java, Selenium WebDriver, and TestNG.

The purpose of this project is to automate and test important functionalities of Facebook, including login, registration, homepage navigation, posting, liking, commenting, profile management, and security testing.

## Technologies Used

- Java 17
- Selenium WebDriver
- TestNG
- Maven
- Google Chrome
- ChromeDriver
- Eclipse / VS Code

## Project Modules

The project contains the following seven testing modules:

| No. | Module | Description |
|---|---|---|
| 1 | Login | Tests Facebook login functionality |
| 2 | Registration | Tests user registration functionality |
| 3 | HomePage | Tests homepage functionality |
| 4 | Post | Tests creating posts |
| 5 | LikeComment | Tests liking and commenting |
| 6 | Profile | Tests profile functionality |
| 7 | Security | Tests security-related scenarios |

## Project Structure

```text
FacebookSeleniumTesting/
│
├── src/
│   ├── main/
│   └── test/
│
├── testng.xml
├── pom.xml
├── README.md
└── .gitignore
```

## Prerequisites

Before running this project, make sure you have installed:

1. Java JDK 17 or above
2. Apache Maven
3. Google Chrome Browser
4. Selenium WebDriver dependencies
5. TestNG dependencies

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/FacebookSeleniumTesting.git
```

### 2. Navigate to the Project

```bash
cd FacebookSeleniumTesting
```

### 3. Install Dependencies

```bash
mvn clean install
```

### 4. Run Test Cases

Execute all configured TestNG test suites:

```bash
mvn test
```

Alternatively, run the TestNG suite using:

```bash
mvn test -DsuiteXmlFile=testng.xml
```

## Testing Framework

- TestNG is used to organize and execute test cases.
- Selenium WebDriver is used for browser automation.
- Maven manages project dependencies.
- Java is used to implement automation scripts.

## Test Reports

Test execution reports can be found in:

```text
target/surefire-reports/
```

## Important Note

This project is developed for educational and automation testing purposes.

Use only authorized test accounts and environments. Do not store personal passwords, cookies, session profiles, or authentication tokens in the repository.

## Author

**Manish Kumar**

B.E. Computer Science and Engineering

## License

This project is intended for educational purposes.
