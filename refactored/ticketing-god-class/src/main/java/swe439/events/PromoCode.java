package swe439.events;

import java.time.*;
import java.util.*;

public final class PromoCode {
  private final String code;
  private final int discountBasisPoints;
  private final long maximumDiscountCents;
  private final LocalDateTime expiresAt;
  private boolean enabled = true;

  public PromoCode(
      String code, int discountBasisPoints, long maximumDiscountCents, LocalDateTime expiresAt) {
    if (code == null
        || code.isBlank()
        || discountBasisPoints < 0
        || discountBasisPoints > 10000
        || maximumDiscountCents < 0) throw new IllegalArgumentException("Invalid promotion");
    this.code = code;
    this.discountBasisPoints = discountBasisPoints;
    this.maximumDiscountCents = maximumDiscountCents;
    this.expiresAt = Objects.requireNonNull(expiresAt);
  }

  public String getCode() {
    return code;
  }

  public int getDiscountBasisPoints() {
    return discountBasisPoints;
  }

  public long getMaximumDiscountCents() {
    return maximumDiscountCents;
  }

  public boolean isValidAt(LocalDateTime now) {
    return enabled && now.isBefore(expiresAt);
  }

  public void disable() {
    enabled = false;
  }
}
