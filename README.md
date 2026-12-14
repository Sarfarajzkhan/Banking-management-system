# Banking Management System

A full-stack Java web application that simulates core retail-banking operations: account opening with KYC document capture, cash deposit and withdrawal, fund transfers between accounts, and passbook / transaction history. It is built on **Java Servlets, JSP and JDBC (MySQL)** and follows an MVC-style layered design. It has two separate portals: one for bank staff (Admin) and one for account holders (User).

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?logo=openjdk&logoColor=white)
![Servlets](https://img.shields.io/badge/Java%20Servlets-4.0-007396?logo=java&logoColor=white)
![JSP](https://img.shields.io/badge/JSP-Server%20Pages-007396)
![JDBC](https://img.shields.io/badge/JDBC-MySQL-4479A1?logo=mysql&logoColor=white)
![Apache Tomcat](https://img.shields.io/badge/Apache%20Tomcat-9.0-F8DC75?logo=apachetomcat&logoColor=black)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.2-7952B3?logo=bootstrap&logoColor=white)
![jQuery](https://img.shields.io/badge/jQuery-3.6-0769AD?logo=jquery&logoColor=white)
![Eclipse](https://img.shields.io/badge/IDE-Eclipse-2C2255?logo=eclipseide&logoColor=white)

---

## Table of Contents

- [Key Features](#key-features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Database Setup](#database-setup)
  - [Configuration](#configuration)
  - [Running the Application](#running-the-application)
- [Application Walkthrough](#application-walkthrough)
- [Future Improvements](#future-improvements)

---

## Key Features

### Admin (Bank Staff) Portal
- **Secure admin login** using an admin ID, password, security question and security answer.
- **Multi-step account opening wizard** (3 forms) that collects personal details, address, nominee, account type, income, occupation, Aadhaar and PAN, and service options (debit card, credit card, net banking, cheque book).
- **KYC document capture**: the customer's photo, identity proof and signature are stored as **BLOBs** in MySQL.
- **Automatic account provisioning**: a unique account number (`IPB` + sequence) is generated, a login record with a random MPIN is created, and a zero-balance ledger entry is initialised.
- **Cash deposit**: updates the balance and records a transaction with a generated transaction ID.
- **Cash withdrawal with identity verification**: the account holder's name is checked, then the stored **photo and signature are rendered (Base64)** so staff can verify them visually before paying out. Withdrawals that exceed the available balance are rejected.
- **Passbook view**: shows any account's full transaction history and current balance.
- **Security question update** for the admin account (password re-check required first).

### User (Account Holder) Portal
- **Login** with account number, MPIN, security question and answer.
- **Fund transfer** to another account, with checks that the recipient exists and that the sender has enough balance. Both sides get a transaction entry, with the counterparty account number masked.
- **Transaction history / passbook** with the current balance.
- **Security question change** (MPIN verification first).

### Public Pages
- Home page with an image carousel, **Contact Us** form (messages saved to the database), and shared header and footer components.

### Cross-cutting
- **Servlet Filters** (`AdminLoginFilter`, `UserLoginFilter`) protect admin and user pages based on the session.
- All database access uses **`PreparedStatement`** with parameter binding.
- Database settings live outside the code in a `ResourceBundle` properties file.

---

## Tech Stack

| Layer            | Technology                                                                 |
|------------------|----------------------------------------------------------------------------|
| Language         | Java (8+, uses `java.time.LocalDateTime`)                                  |
| Web / Controller | Java Servlets 4.0 (`@WebServlet`, `@WebFilter` annotations), `HttpSession` |
| View             | JSP, HTML5, CSS3, Bootstrap 5.2, jQuery 3.6 / jQuery UI, Font Awesome 5   |
| Persistence      | JDBC, MySQL (`com.mysql.jdbc.Driver`)                                      |
| Server           | Apache Tomcat 9.0                                                          |
| IDE / Build      | Eclipse Dynamic Web Project (no Maven/Gradle build for the main app)       |
| Utilities        | iText (PDF prototype in `PdgGenerator/`)                                   |

---

## Architecture

The app follows an **MVC-style layered architecture**:

```
Browser (JSP views)
      │  form submit
      ▼
Controller  ──  in.sterling.ctl    (Servlets + Filters: read request, manage session, forward/redirect)
      │  DTO
      ▼
Model       ──  in.sterling.model  (business rules + JDBC queries)
      │
      ▼
ConnectionProvider (singleton JDBC Connection, configured via resource.properties)
      │
      ▼
MySQL database `bank`
```

- **DTOs** (`in.sterling.dto`) carry form data between the controller and model layers.
- **Filters** check for the `uid` (admin) or `userid` (user) session attribute and send unauthenticated requests to the matching login page.

---

## Project Structure

```
Banking-management-system/
├── BankingApp/                         # Main banking web application
│   └── src/main/
│       ├── java/in/sterling/
│       │   ├── bundle/resource.properties   # DB driver, URL, username, password
│       │   ├── ctl/                    # Servlets & Filters (controllers)
│       │   │   ├── AccountOpeningCtl1-3.java
│       │   │   ├── AdminLoginCtl.java / AdminLoginFilter.java
│       │   │   ├── DepositCtl.java / WithdrawalCtl.java / WithdrawalVerifyCtl.java
│       │   │   ├── UserLoginCtl.java / UserLoginFilter.java / UserTransferCtl.java
│       │   │   ├── TransactionCtl.java / ContactCtl.java
│       │   │   └── *SecurityChange*.java / AdminQuestionUpdate.java
│       │   ├── dto/                    # AccountOpenDto, AdminLoginDto, UserLoginDto, ContactDto
│       │   └── model/                  # ConnectionProvider + business/DAO classes
│       └── webapp/
│           ├── *.jsp                   # Views (admin, user, public pages)
│           ├── *.css                   # Stylesheets
│           ├── Images/                 # Carousel / UI images
│           └── WEB-INF/web.xml
├── PdgGenerator/                       # Standalone prototype: export transactions to PDF (iText)
├── Mail/                               # Maven scaffold for e-mail (JavaMail dependency only)
├── Image_Upload/                       # Maven webapp scaffold (placeholder)
├── OnlineBillingSystem/                # Separate, unfinished project scaffold
└── Servers/                            # Eclipse Tomcat 9 server configuration
```

---

## Database Schema

The app uses a MySQL database named **`bank`**. The repository has no SQL script. The tables below were **reconstructed from the queries in the code**, so data types are suggestions only.

| Table                  | Purpose                              | Key columns (as used in code)                                                                                                                                                                                                                       |
|------------------------|--------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `adminlogin`           | Bank staff credentials               | `AdminId`, `AdminPassword`, `AdminSecurityQuestion`, `AdminSecurityAnswer`                                                                                                                                                                          |
| `accountholderdetails` | Customer KYC profile                 | `CustomerNumber`, `Name`, `Nominee`, `Gender`, `AgeRange`, `MobileNumber`, `EmailId`, `Country`, `State`, `City`, `StreetName`, `Pincode`, `AccountType`, `MonthlyIncome`, `Occupation`, `MarritalStatus`, `DateOfBirth`, `AadharNumber`, `PanCard`, `Photo` (BLOB), `IdentityCard` (BLOB), `Signature` (BLOB), `DebitCard`, `InternetBanking`, `CreditCard`, `ChequeBook`, `AccountNumber` |
| `userlogin`            | Account holder login                 | `AccountNumber`, `MpinNumber`, `SecurityQuestion`, `SecurityAnswer`                                                                                                                                                                                 |
| `accountbalance`       | Current balance per account          | `AccountNumber`, `Balance`                                                                                                                                                                                                                          |
| `transactionhistory`   | Ledger of all credits/debits         | `AccountNumber`, `TransactionDate`, `TransferAmount` (debit), `RecieveAmount` (credit), `TransactionId`, `RecievedFrom`, `SendTo`                                                                                                                    |
| `contactmessage`       | Contact Us form submissions          | name, email, mobile, message (4 columns, in that order)                                                                                                                                                                                             |

<details>
<summary>Suggested DDL (reconstructed)</summary>

```sql
CREATE DATABASE IF NOT EXISTS bank;
USE bank;

CREATE TABLE adminlogin (
  AdminId               VARCHAR(50) PRIMARY KEY,
  AdminPassword         VARCHAR(100) NOT NULL,
  AdminSecurityQuestion VARCHAR(255),
  AdminSecurityAnswer   VARCHAR(255)
);

CREATE TABLE accountholderdetails (
  CustomerNumber  INT AUTO_INCREMENT PRIMARY KEY,
  Name            VARCHAR(150),
  Nominee         VARCHAR(100),
  Gender          VARCHAR(10),
  AgeRange        VARCHAR(20),
  MobileNumber    VARCHAR(15),
  EmailId         VARCHAR(100),
  Country         VARCHAR(50),
  State           VARCHAR(50),
  City            VARCHAR(50),
  StreetName      VARCHAR(150),
  Pincode         VARCHAR(10),
  AccountType     VARCHAR(30),
  MonthlyIncome   VARCHAR(30),
  Occupation      VARCHAR(50),
  MarritalStatus  VARCHAR(20),
  DateOfBirth     VARCHAR(20),
  AadharNumber    VARCHAR(20),
  PanCard         VARCHAR(20),
  Photo           LONGBLOB,
  IdentityCard    LONGBLOB,
  Signature       LONGBLOB,
  DebitCard       VARCHAR(10),
  InternetBanking VARCHAR(10),
  CreditCard      VARCHAR(10),
  ChequeBook      VARCHAR(10),
  AccountNumber   VARCHAR(20) UNIQUE
);

-- Column order matters: the code reads userlogin columns by position.
CREATE TABLE userlogin (
  AccountNumber    VARCHAR(20) PRIMARY KEY,
  MpinNumber       INT,
  SecurityQuestion VARCHAR(255),
  SecurityAnswer   VARCHAR(255)
);

CREATE TABLE accountbalance (
  AccountNumber VARCHAR(20) PRIMARY KEY,
  Balance       DOUBLE DEFAULT 0
);

-- Column order matters: transaction history is read by position.
CREATE TABLE transactionhistory (
  AccountNumber   VARCHAR(20),
  TransactionDate VARCHAR(40),
  TransferAmount  DOUBLE,
  RecieveAmount   DOUBLE,
  TransactionId   VARCHAR(40),
  RecievedFrom    VARCHAR(100),
  SendTo          VARCHAR(100)
);

CREATE TABLE contactmessage (
  Name    VARCHAR(100),
  Email   VARCHAR(100),
  Mobile  VARCHAR(15),
  Message TEXT
);
```
</details>

---

## Getting Started

### Prerequisites

- **JDK 8 or later**
- **Apache Tomcat 9.x** (Servlet 4.0 / `javax.servlet`; Tomcat 10+ will not work without migrating to `jakarta.*`)
- **MySQL 5.7 / 8.x**
- **MySQL Connector/J** JAR (not included in the repo; add it to `WEB-INF/lib` or to Tomcat's `lib/`)
- **Eclipse IDE for Enterprise Java** (recommended, since the project is an Eclipse Dynamic Web Project)

### Database Setup

1. Start MySQL and create the schema (see the [suggested DDL](#database-schema) above).
2. Add at least one admin user so you can log in to the staff portal:
   ```sql
   INSERT INTO adminlogin VALUES ('admin', '<your-password>', '<your-question>', '<your-answer>');
   ```

### Configuration

The database connection is read from:

```
BankingApp/src/main/java/in/sterling/bundle/resource.properties
```

```properties
driver=com.mysql.jdbc.Driver          # use com.mysql.cj.jdbc.Driver for Connector/J 8+
url=jdbc:mysql://localhost:3306/bank
uid=<your-mysql-username>
pwd=<your-mysql-password>
```

> **Note:** During account opening, `AdminLoginModel.openNewAccount()` reads the uploaded photo, ID and signature files from a hard-coded local directory. Change that path to match your machine, or replace it with a proper multipart upload (see [Future Improvements](#future-improvements)).

### Running the Application

1. Clone the repository:
   ```bash
   git clone https://github.com/Sarfarajzkhan/Banking-management-system.git
   ```
2. In Eclipse, go to **File > Import > Existing Projects into Workspace** (or create a *Dynamic Web Project* named `BankingApp` that points at the `BankingApp/` folder).
3. Add the MySQL Connector/J JAR to `BankingApp/src/main/webapp/WEB-INF/lib/`.
4. Add an **Apache Tomcat 9** server runtime and deploy `BankingApp` to it.
5. Start the server and open:
   ```
   http://localhost:8080/BankingApp/
   ```

---

## Application Walkthrough

| Flow                 | Entry point             | Servlet(s)                                   |
|----------------------|-------------------------|----------------------------------------------|
| Admin login          | `AdminLoginView.jsp`    | `AdminLoginCtl`                              |
| Open new account     | `AccountOpeningForm1-3.jsp` | `AccountOpeningCtl1` → `2` → `3`         |
| Deposit              | `DepositView.jsp`       | `DepositCtl`                                 |
| Withdrawal           | `WithdrawalView.jsp`    | `WithdrawalVerifyCtl` → `WithdrawalCtl`      |
| Passbook (admin)     | `PassbookView.jsp`      | `PassbookPrint.jsp`                          |
| User login           | `UserLoginView.jsp`     | `UserLoginCtl`                               |
| Fund transfer        | `Transfer.jsp`          | `UserTransferCtl`                            |
| Transaction history  | `UserTransactionPassbook.jsp` | `TransactionCtl`                       |
| Contact us           | `ContactUs.jsp`         | `ContactCtl`                                 |

---

## Future Improvements

- **Security hardening**: hash passwords and MPINs (e.g. BCrypt), add CSRF protection, make the filters `return` after redirecting, and invalidate the session on logout.
- **Transactional integrity**: wrap transfers and withdrawals in a single JDBC transaction (`setAutoCommit(false)` / `commit` / `rollback`) and use `DECIMAL` instead of `double` for money.
- **Real file uploads**: use `@MultipartConfig` / `Part` to stream uploaded KYC documents instead of reading from a local path.
- **Connection pooling**: replace the static singleton connection with a Tomcat JNDI `DataSource` or HikariCP.
- **Build tooling**: migrate to Maven or Gradle with declared dependencies, and add a `schema.sql` and seed data.
- **Move DB access out of JSPs** (`PassbookPrint.jsp`, `UserTransactionPassbook.jsp`, `WithdrawalVerify.jsp`) into the model layer, and use JSTL/EL in views.
- **Downloadable PDF statements**: integrate the `PdgGenerator` iText prototype into the passbook feature.
- **Testing**: add JUnit tests for the model layer and integration tests for the servlets.
- **Housekeeping**: remove compiled `build/` and `target/` output and unrelated scaffolds, and add a `.gitignore`.
