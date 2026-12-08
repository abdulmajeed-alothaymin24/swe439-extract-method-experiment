package swe439.library;

import java.time.*;
import java.util.*;

public final class LibraryReport {
  private final int titles;
  private final int available;
  private final int openLoans;
  private final int overdue;
  private final long collected;

  public LibraryReport(int titles, int available, int openLoans, int overdue, long collected) {
    this.titles = titles;
    this.available = available;
    this.openLoans = openLoans;
    this.overdue = overdue;
    this.collected = collected;
  }

  public int getAvailable() {
    return available;
  }

  public int getOpenLoans() {
    return openLoans;
  }

  public int getOverdue() {
    return overdue;
  }

  public String render() {
    return "Titles="
        + titles
        + ", available="
        + available
        + ", open loans="
        + openLoans
        + ", overdue="
        + overdue
        + ", collected="
        + collected
        + " cents";
  }
}
