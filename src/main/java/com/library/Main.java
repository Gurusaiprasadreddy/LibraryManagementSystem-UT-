package com.library;

import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.model.LendingRecord;
import com.library.model.Member;
import com.library.repository.*;
import com.library.search.AuthorSearchStrategy;
import com.library.search.TitleSearchStrategy;
import com.library.service.ILibraryService;
import com.library.service.LibraryServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Main application runner supporting both automated demo flows and an interactive CLI console.
 */
public class Main {
    public static void main(String[] args) {
        // 1. Initialize Repositories (Data Store)
        IBookRepository bookRepo = new BookRepositoryImpl();
        IMemberRepository memberRepo = new MemberRepositoryImpl();
        ILendingRepository lendingRepo = new LendingRepositoryImpl();

        // 2. Initialize Service Layer and Inject Repositories
        ILibraryService libraryService = new LibraryServiceImpl(bookRepo, memberRepo, lendingRepo);

        // Prepopulate some default books and members for a better starting experience
        prepopulateData(libraryService);

        Scanner scanner = new Scanner(System.in);
        System.out.println("=========================================================");
        System.out.println("      WELCOME TO THE LIBRARY MANAGEMENT SYSTEM LLD");
        System.out.println("=========================================================");
        System.out.println("Select application running mode:");
        System.out.println("  1. Run Automated LLD Simulation Suite (Happy Paths & Edge Cases)");
        System.out.println("  2. Start Interactive CLI Console (Real-time Operations)");
        System.out.print("Enter your choice (1 or 2): ");

        String mode = scanner.nextLine().trim();
        System.out.println();

        if ("1".equals(mode)) {
            runAutomatedSimulation(libraryService);
        } else if ("2".equals(mode)) {
            runInteractiveConsole(libraryService, scanner);
        } else {
            System.out.println("[ERROR] Invalid choice. Defaulting to Interactive CLI Console...");
            runInteractiveConsole(libraryService, scanner);
        }
        scanner.close();
    }

    /**
     * Prepopulates initial books and members.
     */
    private static void prepopulateData(ILibraryService service) {
        service.addBook(new Book("B101", "Clean Code", "Robert C. Martin"));
        service.addBook(new Book("B102", "Design Patterns", "Gang of Four"));
        service.addBook(new Book("B103", "Effective Java", "Joshua Bloch"));
        service.addBook(new Book("B104", "Refactoring", "Martin Fowler"));
        service.addBook(new Book("B105", "Java: The Complete Reference", "Herbert Schildt"));

        service.registerMember(new Member("M001", "Gurusaiprasad Reddy", "guru@example.com"));
        service.registerMember(new Member("M002", "Jane Smith", "jane.smith@example.com"));
    }

    /**
     * Launches the Interactive CLI Menu loop.
     */
    private static void runInteractiveConsole(ILibraryService service, Scanner scanner) {
        boolean exit = false;
        while (!exit) {
            System.out.println("=========================================================");
            System.out.println("          INTERACTIVE LIBRARY CONSOLE MENU");
            System.out.println("=========================================================");
            System.out.println("1. Add a New Book");
            System.out.println("2. Register a New Member");
            System.out.println("3. Issue/Borrow a Book");
            System.out.println("4. Return a Book");
            System.out.println("5. Find/Search Books (Strategy Pattern)");
            System.out.println("6. Display All Books in Catalog");
            System.out.println("7. Display All Registered Members");
            System.out.println("8. Exit Application");
            System.out.println("=========================================================");
            System.out.print("Select an option (1-8): ");

            String option = scanner.nextLine().trim();
            System.out.println();

            switch (option) {
                case "1":
                    addNewBook(service, scanner);
                    break;
                case "2":
                    registerNewMember(service, scanner);
                    break;
                case "3":
                    issueBook(service, scanner);
                    break;
                case "4":
                    returnBook(service, scanner);
                    break;
                case "5":
                    searchBooks(service, scanner);
                    break;
                case "6":
                    printAllBooks(service);
                    break;
                case "7":
                    printAllMembers(service);
                    break;
                case "8":
                    exit = true;
                    System.out.println("Thank you for using the Library Management System! Goodbye.");
                    break;
                default:
                    System.out.println("[WARNING] Invalid option selected. Please enter a number between 1 and 8.");
            }
            System.out.println();
        }
    }

    // --- Interactive Operations Helper Methods ---

    private static void addNewBook(ILibraryService service, Scanner scanner) {
        System.out.println("--- Add a New Book ---");
        System.out.print("Enter Book ID (e.g. B107): ");
        String id = scanner.nextLine().trim();
        if (id.isEmpty()) {
            System.out.println("[ERROR] Book ID cannot be empty.");
            return;
        }
        System.out.print("Enter Book Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Enter Book Author: ");
        String author = scanner.nextLine().trim();

        try {
            service.addBook(new Book(id, title, author));
            System.out.println("[SUCCESS] Book '" + title + "' added successfully!");
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to add book: " + e.getMessage());
        }
    }

    private static void registerNewMember(ILibraryService service, Scanner scanner) {
        System.out.println("--- Register a New Member ---");
        System.out.print("Enter Member ID (e.g. M003): ");
        String id = scanner.nextLine().trim();
        if (id.isEmpty()) {
            System.out.println("[ERROR] Member ID cannot be empty.");
            return;
        }
        System.out.print("Enter Member Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Member Email: ");
        String email = scanner.nextLine().trim();

        try {
            service.registerMember(new Member(id, name, email));
            System.out.println("[SUCCESS] Member '" + name + "' registered successfully!");
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to register member: " + e.getMessage());
        }
    }

    private static void issueBook(ILibraryService service, Scanner scanner) {
        System.out.println("--- Issue a Book ---");
        System.out.print("Enter Book ID to issue: ");
        String bookId = scanner.nextLine().trim();
        System.out.print("Enter Member ID borrowing the book: ");
        String memberId = scanner.nextLine().trim();

        try {
            LendingRecord record = service.issueBook(bookId, memberId);
            System.out.println("[SUCCESS] Book issued successfully!");
            System.out.println("  Transaction details: " + record);
        } catch (LibraryException e) {
            System.out.println("[ERROR] Issue Failed: " + e.getMessage());
        }
    }

    private static void returnBook(ILibraryService service, Scanner scanner) {
        System.out.println("--- Return a Book ---");
        System.out.print("Enter Book ID to return: ");
        String bookId = scanner.nextLine().trim();

        try {
            LendingRecord record = service.returnBook(bookId);
            System.out.println("[SUCCESS] Book returned successfully!");
            double fine = service.calculateFine(record);
            if (fine > 0.0) {
                System.out.println("  [NOTICE] Overdue Fine calculated: $" + String.format("%.2f", fine));
            } else {
                System.out.println("  No fines incurred.");
            }
            System.out.println("  Transaction details: " + record);
        } catch (LibraryException e) {
            System.out.println("[ERROR] Return Failed: " + e.getMessage());
        }
    }

    private static void searchBooks(ILibraryService service, Scanner scanner) {
        System.out.println("--- Find/Search Books (Strategy Pattern) ---");
        System.out.println("1. Search by Title");
        System.out.println("2. Search by Author");
        System.out.print("Select search strategy (1 or 2): ");
        String type = scanner.nextLine().trim();

        System.out.print("Enter search keyword/phrase: ");
        String query = scanner.nextLine().trim();

        List<Book> results;
        if ("1".equals(type)) {
            results = service.searchBooks(new TitleSearchStrategy(), query);
        } else if ("2".equals(type)) {
            results = service.searchBooks(new AuthorSearchStrategy(), query);
        } else {
            System.out.println("[ERROR] Invalid strategy choice. Searching by Title by default...");
            results = service.searchBooks(new TitleSearchStrategy(), query);
        }

        System.out.println();
        System.out.println("--- Search Results (Total: " + results.size() + ") ---");
        if (results.isEmpty()) {
            System.out.println("  No matching books found.");
        } else {
            results.forEach(b -> System.out.printf("  [Book ID: %-5s] Title: %-32s | Author: %-20s | Status: %s\n",
                    b.getId(), b.getTitle(), b.getAuthor(), b.getStatus()));
        }
    }

    private static void printAllBooks(ILibraryService service) {
        System.out.println("--- Complete Book Catalog ---");
        List<Book> books = service.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("  No books are present in the catalog.");
        } else {
            for (Book book : books) {
                System.out.printf("  [Book ID: %-5s] Title: %-32s | Author: %-20s | Status: %s\n",
                        book.getId(), book.getTitle(), book.getAuthor(), book.getStatus());
            }
        }
    }

    private static void printAllMembers(ILibraryService service) {
        System.out.println("--- Registered Library Members ---");
        List<Member> members = service.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("  No registered members found.");
        } else {
            for (Member member : members) {
                System.out.printf("  [Member ID: %-5s] Name: %-22s | Email: %s\n",
                        member.getId(), member.getName(), member.getEmail());
            }
        }
    }

    // --- Static Automated Simulation ---

    private static void runAutomatedSimulation(ILibraryService libraryService) {
        System.out.println("=========================================================");
        System.out.println("      AUTOMATED LLD SIMULATION SUITE RUNNING");
        System.out.println("=========================================================");

        System.out.println("--- 1. Checking Prepopulated Books ---");
        printAllBooks(libraryService);
        System.out.println();

        System.out.println("--- 2. Checking Registered Members ---");
        printAllMembers(libraryService);
        System.out.println();

        // Issue book
        System.out.println("--- 3. Issuing Books ---");
        try {
            System.out.println("[ACTION] Issuing 'Clean Code' (B101) to Gurusaiprasad (M001)...");
            LendingRecord record1 = libraryService.issueBook("B101", "M001");
            System.out.println("[SUCCESS] Book issued successfully: " + record1);
        } catch (LibraryException e) {
            System.out.println("[ERROR] Failed to issue book: " + e.getMessage());
        }

        printAllBooks(libraryService);
        System.out.println();

        // Duplicate checks
        System.out.println("--- 4. Checking Duplicate Borrow Verification (Should Fail) ---");
        try {
            System.out.println("[ACTION] Attempting to issue 'Clean Code' (B101) to Jane Smith (M002)...");
            libraryService.issueBook("B101", "M002");
        } catch (LibraryException e) {
            System.out.println("[EXPECTED EXCEPTION] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        System.out.println();

        // Returning book
        System.out.println("--- 5. Returning Books ---");
        try {
            System.out.println("[ACTION] Returning 'Clean Code' (B101)...");
            LendingRecord returnedRecord = libraryService.returnBook("B101");
            System.out.println("[SUCCESS] Book returned: " + returnedRecord);
        } catch (LibraryException e) {
            System.out.println("[ERROR] Failed to return book: " + e.getMessage());
        }

        printAllBooks(libraryService);
        System.out.println();

        // Limits checks
        System.out.println("--- 6. Borrowing Limit Verification (Max 5 books) ---");
        Book book6 = new Book("B106", "Introduction to Algorithms", "Thomas H. Cormen");
        libraryService.addBook(book6);

        System.out.println("[ACTION] Gurusaiprasad is attempting to issue books B101, B102, B103, B104, B105...");
        try {
            libraryService.issueBook("B101", "M001");
            libraryService.issueBook("B102", "M001");
            libraryService.issueBook("B103", "M001");
            libraryService.issueBook("B104", "M001");
            libraryService.issueBook("B105", "M001");
            System.out.println("[SUCCESS] 5 books successfully issued to M001.");
        } catch (LibraryException e) {
            System.out.println("[ERROR] Unexpected error: " + e.getMessage());
        }

        // Attempting 6th book borrow
        try {
            System.out.println("[ACTION] Attempting to issue B106 (6th book) to M001...");
            libraryService.issueBook("B106", "M001");
        } catch (LibraryException e) {
            System.out.println("[EXPECTED EXCEPTION] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        System.out.println();

        // Overdue Fine check
        System.out.println("--- 7. Overdue Fine Calculation Demo ---");
        LendingRecord overdueRecord = new LendingRecord("TX-TEMP", "B101", "M002", LocalDate.now().minusDays(20), 14);
        double fine = libraryService.calculateFine(overdueRecord);
        System.out.println("[SUCCESS] Calculated Fine for 6 overdue days: $" + String.format("%.2f", fine) + " (Expected: $9.00)");
        System.out.println();

        System.out.println("=========================================================");
        System.out.println("             LLD AUTOMATED SIMULATION COMPLETED");
        System.out.println("=========================================================");
    }
}
