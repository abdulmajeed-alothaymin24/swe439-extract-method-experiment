package swe439.clinic;

import java.time.*;
import java.util.*;

public final class InsurancePlan {
  private final String provider;
  private final int coverageBasisPoints;
  private final long encounterDeductibleCents;

  public InsurancePlan(String provider, int coverageBasisPoints, long encounterDeductibleCents) {
    if (coverageBasisPoints < 0 || coverageBasisPoints > 10000 || encounterDeductibleCents < 0)
      throw new IllegalArgumentException("Invalid insurance");
    this.provider = Objects.requireNonNull(provider);
    this.coverageBasisPoints = coverageBasisPoints;
    this.encounterDeductibleCents = encounterDeductibleCents;
  }

  public String getProvider() {
    return provider;
  }

  public int getCoverageBasisPoints() {
    return coverageBasisPoints;
  }

  public long getEncounterDeductibleCents() {
    return encounterDeductibleCents;
  }

  public static InsurancePlan selfPay() {
    return new InsurancePlan("Self pay", 0, 0);
  }
}
