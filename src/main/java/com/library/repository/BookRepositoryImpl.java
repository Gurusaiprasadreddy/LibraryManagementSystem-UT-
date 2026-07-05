package com.library.repository;

import com.library.model.Book;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory thread-safe implementation of IBookRepository.
 */
public class BookRepositoryImpl implements IBookRepository {
    private final Map<String, Book> books = new ConcurrentHashMap<>();

    @Override
    public void save(Book book) {
        if (book != null && book.getId() != null) {
            books.put(book.getId(), book);
        }
    }

    @Override
    public Optional<Book> findById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    @Override
    public void deleteById(String id) {
        if (id != null) {
            books.remove(id);
        }
    }
}
