package swe439.clinic;

import java.time.*;
import java.util.*;

public final class ClinicalNote {
  private final String authorId;
  private final LocalDateTime recordedAt;
  private final String text;

  public ClinicalNote(String authorId, LocalDateTime recordedAt, String text) {
    if (text == null || text.isBlank()) throw new IllegalArgumentException("Empty clinical note");
    this.authorId = authorId;
    this.recordedAt = Objects.requireNonNull(recordedAt);
    this.text = text;
  }

  public String getAuthorId() {
    return authorId;
  }

  public String render() {
    return recordedAt + " " + authorId + ": " + text;
  }
}
