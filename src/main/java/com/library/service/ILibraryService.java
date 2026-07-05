package com.library.service;

import com.library.model.Book;
import com.library.model.LendingRecord;
import com.library.model.Member;
import com.library.search.BookSearchStrategy;
import com.library.exception.LibraryException;

import java.util.List;

/**
 * Service interface defining the core business actions in the Library Management System.
 */
public interface ILibraryService {
    void addBook(Book book);
    void registerMember(Member member);
    LendingRecord issueBook(String bookId, String memberId) throws LibraryException;
    LendingRecord returnBook(String bookId) throws LibraryException;
    List<Book> searchBooks(BookSearchStrategy strategy, String query);
    List<Book> getAllBooks();
    List<Member> getAllMembers();
    List<LendingRecord> getLendingHistory(String memberId);
    double calculateFine(LendingRecord record);
}
