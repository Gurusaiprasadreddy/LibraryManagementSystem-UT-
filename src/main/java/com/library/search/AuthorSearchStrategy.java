package com.library.search;

import com.library.model.Book;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete strategy to search books by author (case-insensitive substring match).
 */
public class AuthorSearchStrategy implements BookSearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        if (query == null || query.trim().isEmpty()) {
            return books;
        }
        String lowerQuery = query.toLowerCase();
        return books.stream()
                .filter(book -> book.getAuthor().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }
}
