package swe439.clinic;

import java.time.*;
import java.util.*;

public final class PriceQuote {
  private final long subtotal;
  private final long insurer;
  private final long patient;

  public PriceQuote(long subtotal, long insurer, long patient) {
    if (subtotal != insurer + patient || insurer < 0 || patient < 0)
      throw new IllegalArgumentException("Unbalanced quote");
    this.subtotal = subtotal;
    this.insurer = insurer;
    this.patient = patient;
  }

  public long getSubtotal() {
    return subtotal;
  }

  public long getInsurer() {
    return insurer;
  }

  public long getPatient() {
    return patient;
  }

  public String render() {
    return "Total=" + subtotal + ", insurer=" + insurer + ", patient=" + patient + " cents";
  }
}
