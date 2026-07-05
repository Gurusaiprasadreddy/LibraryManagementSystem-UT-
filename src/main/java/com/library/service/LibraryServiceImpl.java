package com.library.service;

import com.library.model.Book;
import com.library.model.LendingRecord;
import com.library.model.Member;
import com.library.model.enums.BookStatus;
import com.library.model.enums.LendingStatus;
import com.library.repository.IBookRepository;
import com.library.repository.ILendingRepository;
import com.library.repository.IMemberRepository;
import com.library.search.BookSearchStrategy;
import com.library.exception.BookNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.BookNotAvailableException;
import com.library.exception.LibraryException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * Concrete implementation of the ILibraryService.
 */
public class LibraryServiceImpl implements ILibraryService {
    private final IBookRepository bookRepository;
    private final IMemberRepository memberRepository;
    private final ILendingRepository lendingRepository;

    private static final int MAX_BORROW_LIMIT = 5;
    private static final int BORROW_DURATION_DAYS = 14;
    private static final double DAILY_FINE_RATE = 1.50; // $1.50 per day overdue

    public LibraryServiceImpl(IBookRepository bookRepository, 
                              IMemberRepository memberRepository, 
                              ILendingRepository lendingRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.lendingRepository = lendingRepository;
    }

    @Override
    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        bookRepository.save(book);
    }

    @Override
    public void registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null");
        }
        memberRepository.save(member);
    }

    @Override
    public synchronized LendingRecord issueBook(String bookId, String memberId) throws LibraryException {
        // 1. Verify book existence
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException("Book with ID " + bookId + " not found."));

        // 2. Verify member existence
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException("Member with ID " + memberId + " not found."));

        // 3. Verify book availability
        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new BookNotAvailableException("Book '" + book.getTitle() + "' (ID: " + bookId + 
                    ") is not available. Current status: " + book.getStatus());
        }

        // 4. Verify member borrowing limit
        List<LendingRecord> memberHistory = lendingRepository.findByMemberId(memberId);
        long activeLoansCount = memberHistory.stream()
                .filter(r -> r.getStatus() == LendingStatus.ACTIVE || r.getStatus() == LendingStatus.OVERDUE)
                .count();

        if (activeLoansCount >= MAX_BORROW_LIMIT) {
            throw new LibraryException("Member '" + member.getName() + "' has reached the maximum borrowing limit of " + 
                    MAX_BORROW_LIMIT + " books.");
        }

        // 5. Update book status and create transaction record
        book.setStatus(BookStatus.ISSUED);
        bookRepository.save(book);

        String recordId = UUID.randomUUID().toString().substring(0, 8);
        LendingRecord record = new LendingRecord(recordId, bookId, memberId, LocalDate.now(), BORROW_DURATION_DAYS);
        lendingRepository.save(record);

        return record;
    }

    @Override
    public synchronized LendingRecord returnBook(String bookId) throws LibraryException {
        // 1. Verify book existence
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException("Book with ID " + bookId + " not found."));

        // 2. Find the active lending transaction
        LendingRecord record = lendingRepository.findActiveByBookId(bookId)
                .orElseThrow(() -> new LibraryException("No active borrowing record found for book ID: " + bookId));

        // 3. Update book status back to AVAILABLE
        book.setStatus(BookStatus.AVAILABLE);
        bookRepository.save(book);

        // 4. Finalize the lending transaction
        record.setReturnDate(LocalDate.now());
        lendingRepository.save(record);

        return record;
    }

    @Override
    public List<Book> searchBooks(BookSearchStrategy strategy, String query) {
        return strategy.search(bookRepository.findAll(), query);
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    @Override
    public List<LendingRecord> getLendingHistory(String memberId) {
        return lendingRepository.findByMemberId(memberId);
    }

    @Override
    public double calculateFine(LendingRecord record) {
        if (record == null) return 0.0;

        LocalDate returnOrCurrentDate = record.getReturnDate();
        if (returnOrCurrentDate == null) {
            // Not returned yet, calculate up to current date
            returnOrCurrentDate = LocalDate.now();
        }

        if (returnOrCurrentDate.isAfter(record.getDueDate())) {
            long daysOverdue = ChronoUnit.DAYS.between(record.getDueDate(), returnOrCurrentDate);
            return daysOverdue * DAILY_FINE_RATE;
        }

        return 0.0;
    }
}
