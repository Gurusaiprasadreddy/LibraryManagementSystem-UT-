package com.library.search;

import com.library.model.Book;
import java.util.List;

/**
 * Strategy interface for book searching algorithms.
 */
public interface BookSearchStrategy {
    List<Book> search(List<Book> books, String query);
}
