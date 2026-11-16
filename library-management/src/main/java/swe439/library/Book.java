package swe439.library;

import java.time.*;
import java.util.*;

public final class Book {
  private final String isbn;
  private final String title;
  private final Author author;
  private final Publisher publisher;
  private final String category;

  public Book(String isbn, String title, Author author, Publisher publisher, String category) {
    if (isbn == null || isbn.isBlank() || title == null || title.isBlank())
      throw new IllegalArgumentException("ISBN and title required");
    this.isbn = isbn;
    this.title = title;
    this.author = Objects.requireNonNull(author);
    this.publisher = Objects.requireNonNull(publisher);
    this.category = Objects.requireNonNull(category);
  }

  public String getIsbn() {
    return isbn;
  }

  public String getTitle() {
    return title;
  }

  public Author getAuthor() {
    return author;
  }

  public Publisher getPublisher() {
    return publisher;
  }

  public String getCategory() {
    return category;
  }

  public boolean matches(String term) {
    return title.toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT))
        || author.matches(term);
  }
}
