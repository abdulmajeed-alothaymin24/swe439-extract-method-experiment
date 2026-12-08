package swe439.library;

import java.time.*;
import java.util.*;

public final class Inventory {
  private final Map<String, Book> titles = new LinkedHashMap<>();
  private final Map<String, BookCopy> copies = new LinkedHashMap<>();

  public void addBook(Book book) {
    if (titles.putIfAbsent(book.getIsbn(), book) != null)
      throw new IllegalArgumentException("Duplicate ISBN");
  }

  public Book book(String isbn) {
    Book b = titles.get(isbn);
    if (b == null) throw new IllegalArgumentException("Unknown ISBN: " + isbn);
    return b;
  }

  public void addCopy(BookCopy copy) {
    if (book(copy.getBook().getIsbn()) != copy.getBook())
      throw new IllegalArgumentException("Unregistered book instance");
    if (copies.putIfAbsent(copy.getBarcode(), copy) != null)
      throw new IllegalArgumentException("Duplicate barcode");
  }

  public BookCopy copy(String barcode) {
    BookCopy c = copies.get(barcode);
    if (c == null) throw new IllegalArgumentException("Unknown barcode");
    return c;
  }

  public List<Book> books() {
    return List.copyOf(titles.values());
  }

  public List<BookCopy> copies() {
    return List.copyOf(copies.values());
  }
}
