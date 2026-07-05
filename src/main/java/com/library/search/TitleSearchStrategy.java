package com.library.search;

import com.library.model.Book;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete strategy to search books by title (case-insensitive substring match).
 */
public class TitleSearchStrategy implements BookSearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        if (query == null || query.trim().isEmpty()) {
            return books;
        }
        String lowerQuery = query.toLowerCase();
        return books.stream()
                .filter(book -> book.getTitle().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }
}
