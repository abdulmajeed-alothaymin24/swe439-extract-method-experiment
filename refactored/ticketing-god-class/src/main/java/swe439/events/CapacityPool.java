package swe439.events;

import java.time.*;
import java.util.*;

public final class CapacityPool {
  private final int capacity;
  private int held;
  private int sold;

  public CapacityPool(int capacity) {
    if (capacity < 1) throw new IllegalArgumentException("Positive capacity required");
    this.capacity = capacity;
  }

  public int getCapacity() {
    return capacity;
  }

  public int getHeld() {
    return held;
  }

  public int getSold() {
    return sold;
  }

  public int available() {
    return capacity - held - sold;
  }

  public void hold(int quantity) {
    if (quantity < 1 || quantity > available())
      throw new IllegalStateException("Insufficient capacity");
    held += quantity;
  }

  public void release(int quantity) {
    if (quantity < 1 || quantity > held) throw new IllegalStateException("Invalid hold release");
    held -= quantity;
  }

  public void sellHeld(int quantity) {
    if (quantity < 1 || quantity > held) throw new IllegalStateException("Missing hold");
    held -= quantity;
    sold += quantity;
  }

  public void returnSold() {
    if (sold < 1) throw new IllegalStateException("No sold ticket to return");
    sold--;
  }
}
