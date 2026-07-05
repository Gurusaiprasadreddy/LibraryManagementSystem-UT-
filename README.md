# Library Management System - Low-Level Design (LLD)

A robust, clean, and highly extensible **Library Management System** implemented in **Java 17** using modern Low-Level Design (LLD) practices and **SOLID principles**.

---

## 📖 Project Overview & Problem Statement

The objective of this project is to model real-world library operations programmatically. The system manages core library features:
* **Catalog Management**: Adding and managing book copies in the library catalog.
* **Member Management**: Registering and managing library members.
* **Borrow & Return Operations**: Issuing books to members, returning books, tracking borrowing durations, and enforcing validation rules.
* **Availability Tracking**: Real-time updates to book states.
* **Double-Issue Prevention**: Preventing the same book copy from being issued to multiple members simultaneously.
* **Limit Checks**: Enforcing borrowing limits (e.g., maximum of 5 books per member).
* **Fine Estimation**: Tracking overdue items and calculating daily fines.

---

## 🛠️ High-Level & Low-Level Design Architecture

The system is decoupled using a layered architecture: **Presentation (Main)** -> **Service Layer** -> **Repository (Data Store) Layer**, relying on interfaces rather than concrete implementations (Dependency Inversion Principle).

### Design Class Diagram (Textual Representation)

```
+---------------------------------------------------------------------------------+
|                                     Main                                        |
|  (App Entrypoint, wires up dependencies, boots in-memory DBs & triggers demo)    |
+---------------------------------------------------------------------------------+
                                         |
                                         v
                      +--------------------------------------+
                      |          <<Interface>>               |
                      |         ILibraryService              |
                      +--------------------------------------+
                                         ^
                                         |
                      +--------------------------------------+
                      |         LibraryServiceImpl           |
                      +--------------------------------------+
                        /                |                 \
                       /                 |                  \
                      v                  v                   v
            +------------------+ +------------------+ +------------------+
            |  <<Interface>>   | |  <<Interface>>   | |  <<Interface>>   |
            | IBookRepository  | | IMemberRepository| |ILendingRepository|
            +------------------+ +------------------+ +------------------+
                     ^                    ^                    ^
                     |                    |                    |
            +------------------+ +------------------+ +------------------+
            |BookRepositoryImpl| |MemberRepositoryImpl|LendingRepositoryImpl
            +------------------+ +------------------+ +------------------+
```

### Strategy Pattern for Searching Books
To keep the search functionality open for extension but closed for modification (**Open-Closed Principle**), search operations are designed using the **Strategy Pattern**:

```
           +-----------------------------+
           |        <<Interface>>        |
           |      BookSearchStrategy     |
           +-----------------------------+
               ^                     ^
               |                     |
     +-------------------+ +-------------------+
     |TitleSearchStrategy| |AuthorSearchStrategy|
     +-------------------+ +-------------------+
```

---

## 🧱 SOLID Principles Applied

1. **Single Responsibility Principle (SRP)**
   * **Models** (`Book`, `Member`, `LendingRecord`) only store and manage entity state.
   * **Repositories** (e.g., `BookRepositoryImpl`) only perform basic CRUD data access operations on their in-memory data store.
   * **Services** (`LibraryServiceImpl`) encapsulate the core library business rules and orchestrate lending policies.

2. **Open-Closed Principle (OCP)**
   * Extending search criteria (e.g., searching by Publication Year or Genre) does not require modifying `LibraryServiceImpl`. You only need to create a new class implementing the `BookSearchStrategy` interface.

3. **Liskov Substitution Principle (LSP)**
   * Every repository class correctly implements its repository interface. For example, `BookRepositoryImpl` can be safely substituted wherever `IBookRepository` is expected without altering the correctness of the application.

4. **Interface Segregation Principle (ISP)**
   * Interface definitions are split logically. A class that only needs to fetch or save books depends on `IBookRepository`, while lending logic is segregated into `ILendingRepository`.

5. **Dependency Inversion Principle (DIP)**
   * High-level services (like `LibraryServiceImpl`) depend on abstraction interfaces (`IBookRepository`, `IMemberRepository`, `ILendingRepository`) rather than concrete database implementation classes. Dependencies are injected via the constructor.

---

## 📂 Project Structure

```
Library-Management-System/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── library/
│                   ├── Main.java                        # App Runner & Scenario Demo
│                   ├── model/
│                   │   ├── Book.java                    # Book Entity Model
│                   │   ├── Member.java                  # Member Entity Model
│                   │   ├── LendingRecord.java           # Lending Transaction Model
│                   │   └── enums/
│                   │       ├── BookStatus.java          # Book states (AVAILABLE, ISSUED, etc.)
│                   │       └── LendingStatus.java       # Lending states (ACTIVE, RETURNED, OVERDUE)
│                   │
│                   ├── repository/
│                   │   ├── IBookRepository.java         # Book Data Interface
│                   │   ├── BookRepositoryImpl.java      # Book In-Memory Data Access
│                   │   ├── IMemberRepository.java       # Member Data Interface
│                   │   ├── MemberRepositoryImpl.java    # Member In-Memory Data Access
│                   │   ├── ILendingRepository.java      # Lending Data Interface
│                   │   └── LendingRepositoryImpl.java   # Lending In-Memory Data Access
│                   │
│                   ├── search/
│                   │   ├── BookSearchStrategy.java      # Strategy Interface for Book Search
│                   │   ├── TitleSearchStrategy.java     # Search by Title Concrete Strategy
│                   │   └── AuthorSearchStrategy.java    # Search by Author Concrete Strategy
│                   │
│                   ├── service/
│                   │   ├── ILibraryService.java         # Core Business Logic Interface
│                   │   └── LibraryServiceImpl.java      # Business Logic Implementor
│                   │
│                   └── exception/
│                       ├── LibraryException.java        # Base System Runtime Exception
│                       ├── BookNotFoundException.java   # Thrown when Book ID is missing
│                       ├── MemberNotFoundException.java # Thrown when Member ID is missing
│                       └── BookNotAvailableException.java# Thrown when Borrowing checked-out books
│
├── pom.xml                                              # Maven build script
├── run.bat                                              # One-click Windows runner script
└── README.md                                            # Documentation
```

---

## 🚀 How to Run the Project

You can compile and run this project using multiple methods.

### Method 1: Using the `run.bat` Script (Windows - Recommended)
Simply double-click the `run.bat` file in the root directory, or execute it from the terminal:
```cmd
run.bat or ./run.bat
```
This script will automatically compile all source code into a `bin/` directory and execute `Main.java` immediately.

### Method 2: Manual Terminal Compilation & Execution (All Platforms)
1. **Navigate to the root directory** of the project.
2. **Compile the source files**:
   ```bash
   javac -d bin src/main/java/com/library/model/enums/*.java src/main/java/com/library/exception/*.java src/main/java/com/library/model/*.java src/main/java/com/library/repository/*.java src/main/java/com/library/search/*.java src/main/java/com/library/service/*.java src/main/java/com/library/Main.java
   ```
3. **Run the program**:
   ```bash
   java -cp bin com.library.Main
   ```

### Method 3: Using Maven
1. **Compile**:
   ```bash
   mvn clean compile
   ```
2. **Run Main Class**:
   ```bash
   mvn exec:java -Dexec.mainClass="com.library.Main"
   ```

---

## 📊 Sample Program Output

```text
=========================================================
      LIBRARY MANAGEMENT SYSTEM LLD - SIMULATION RUNNER
=========================================================
[INFO] System dependencies wired up successfully.

--- 1. Adding Books to Catalog ---
[SUCCESS] Added 6 books to the catalog.
--- Current Catalog Status ---
  [Book ID: B101 ] Title: Clean Code                       | Author: Robert C. Martin     | Status: AVAILABLE
  [Book ID: B102 ] Title: Design Patterns                  | Author: Gang of Four         | Status: AVAILABLE
  [Book ID: B103 ] Title: Effective Java                   | Author: Joshua Bloch         | Status: AVAILABLE
  [Book ID: B104 ] Title: Refactoring                      | Author: Martin Fowler        | Status: AVAILABLE
  [Book ID: B105 ] Title: Java: The Complete Reference     | Author: Herbert Schildt      | Status: AVAILABLE
  [Book ID: B106 ] Title: Introduction to Algorithms       | Author: Thomas H. Cormen     | Status: AVAILABLE

--- 2. Registering Library Members ---
[SUCCESS] Registered 2 members: Gurusaiprasad Reddy and Jane Smith

--- 3. Issuing Books ---
[ACTION] Issuing 'Clean Code' (B101) to Gurusaiprasad (M001)...
[SUCCESS] Book issued successfully: LendingRecord{id='23ad43bc', bookId='B101', memberId='M001', issueDate=2026-07-05, dueDate=2026-07-19, returnDate=null, status=ACTIVE}
--- Current Catalog Status ---
  [Book ID: B101 ] Title: Clean Code                       | Author: Robert C. Martin     | Status: ISSUED
  [Book ID: B102 ] Title: Design Patterns                  | Author: Gang of Four         | Status: AVAILABLE
  [Book ID: B103 ] Title: Effective Java                   | Author: Joshua Bloch         | Status: AVAILABLE
  [Book ID: B104 ] Title: Refactoring                      | Author: Martin Fowler        | Status: AVAILABLE
  [Book ID: B105 ] Title: Java: The Complete Reference     | Author: Herbert Schildt      | Status: AVAILABLE
  [Book ID: B106 ] Title: Introduction to Algorithms       | Author: Thomas H. Cormen     | Status: AVAILABLE

--- 4. Checking Duplicate Borrow Verification (Should Fail) ---
[ACTION] Attempting to issue 'Clean Code' (B101) to Jane Smith (M002)...
[EXPECTED EXCEPTION] BookNotAvailableException: Book 'Clean Code' (ID: B101) is not available. Current status: ISSUED

--- 5. Dynamic Book Search (Strategy Pattern) ---
[ACTION] Searching books with Title containing 'Java'...
 - Found: Book{id='B103', title='Effective Java', author='Joshua Bloch', status=AVAILABLE}
 - Found: Book{id='B105', title='Java: The Complete Reference', author='Herbert Schildt', status=AVAILABLE}
[ACTION] Searching books with Author containing 'Martin'...
 - Found: Book{id='B101', title='Clean Code', author='Robert C. Martin', status=ISSUED}
 - Found: Book{id='B104', title='Refactoring', author='Martin Fowler', status=AVAILABLE}

--- 6. Returning Books ---
[ACTION] Returning 'Clean Code' (B101)...
[SUCCESS] Book returned: LendingRecord{id='23ad43bc', bookId='B101', memberId='M001', issueDate=2026-07-05, dueDate=2026-07-19, returnDate=2026-07-05, status=RETURNED}
--- Current Catalog Status ---
  [Book ID: B101 ] Title: Clean Code                       | Author: Robert C. Martin     | Status: AVAILABLE
  [Book ID: B102 ] Title: Design Patterns                  | Author: Gang of Four         | Status: AVAILABLE
  [Book ID: B103 ] Title: Effective Java                   | Author: Joshua Bloch         | Status: AVAILABLE
  [Book ID: B104 ] Title: Refactoring                      | Author: Martin Fowler        | Status: AVAILABLE
  [Book ID: B105 ] Title: Java: The Complete Reference     | Author: Herbert Schildt      | Status: AVAILABLE
  [Book ID: B106 ] Title: Introduction to Algorithms       | Author: Thomas H. Cormen     | Status: AVAILABLE

--- 7. Invalid ID Exception Verification ---
[ACTION] Issuing non-existent book (B999) to M001...
[EXPECTED EXCEPTION] BookNotFoundException: Book with ID B999 not found.
[ACTION] Issuing B102 to non-existent member (M999)...
[EXPECTED EXCEPTION] MemberNotFoundException: Member with ID M999 not found.

--- 8. Borrowing Limit Verification (Max 5 books) ---
[ACTION] Gurusaiprasad is attempting to issue books B102, B103, B104, B105, B106...
[SUCCESS] 5 books successfully issued to M001.
[ACTION] Attempting to issue B101 (6th book) to M001...
[EXPECTED EXCEPTION] LibraryException: Member 'Gurusaiprasad Reddy' has reached the maximum borrowing limit of 5 books.

--- 9. Overdue Fine Calculation Demo ---
[INFO] Borrow Date: 2026-06-15
[INFO] Due Date: 2026-06-29
[INFO] Return/Current Date: 2026-07-05
[INFO] Overdue Days: 6 days
[SUCCESS] Calculated Fine: $9.00 (Expected: $9.00)

=========================================================
             LLD DEMO RUN COMPLETED SUCCESSFULLY
=========================================================
```
