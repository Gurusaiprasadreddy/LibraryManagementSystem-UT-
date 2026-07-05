package com.library.repository;

import com.library.model.Book;
import java.util.List;
import java.util.Optional;

/**
 * Interface for Book data operations.
 */
public interface IBookRepository {
    void save(Book book);
    Optional<Book> findById(String id);
    List<Book> findAll();
    void deleteById(String id);
}
