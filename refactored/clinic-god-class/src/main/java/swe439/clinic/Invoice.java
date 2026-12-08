package swe439.clinic;

import java.time.*;
import java.util.*;

public final class Invoice {
  private final String id;
  private final String encounterId;
  private final String patientId;
  private final List<ServiceLine> lines;
  private final PriceQuote quote;

  public Invoice(
      String id, String encounterId, String patientId, List<ServiceLine> lines, PriceQuote quote) {
    this.id = id;
    this.encounterId = encounterId;
    this.patientId = patientId;
    this.lines = List.copyOf(lines);
    this.quote = quote;
  }

  public String getId() {
    return id;
  }

  public String getEncounterId() {
    return encounterId;
  }

  public String getPatientId() {
    return patientId;
  }

  public PriceQuote getQuote() {
    return quote;
  }

  public List<ServiceLine> getLines() {
    return lines;
  }

  public String render() {
    return "Invoice " + id + " for " + patientId + ": " + quote.render();
  }
}
