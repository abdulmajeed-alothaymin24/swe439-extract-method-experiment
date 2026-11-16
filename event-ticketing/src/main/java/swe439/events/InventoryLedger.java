package swe439.events;

import java.time.*;
import java.util.*;

public final class InventoryLedger {
  private final Map<String, Map<String, CapacityPool>> performances = new LinkedHashMap<>();

  private Map<String, CapacityPool> pools(String id) {
    Map<String, CapacityPool> pools = performances.get(id);
    if (pools == null) throw new IllegalArgumentException("No inventory for performance");
    return pools;
  }

  public void create(String performanceId) {
    if (performances.putIfAbsent(performanceId, new LinkedHashMap<>()) != null)
      throw new IllegalArgumentException("Duplicate inventory");
  }

  public void addType(String performanceId, TicketType type) {
    if (pools(performanceId)
            .putIfAbsent(type.getId(), new CapacityPool(type.getSection().getCapacity()))
        != null) throw new IllegalArgumentException("Duplicate ticket pool");
  }

  public CapacityPool pool(String performanceId, String typeId) {
    CapacityPool p = pools(performanceId).get(typeId);
    if (p == null) throw new IllegalArgumentException("Unknown ticket pool");
    return p;
  }

  public void hold(String performanceId, List<ReservationItem> items) {
    for (ReservationItem item : items)
      if (item.getQuantity() > pool(performanceId, item.getTypeId()).available())
        throw new IllegalStateException("Insufficient capacity");
    for (ReservationItem item : items)
      pool(performanceId, item.getTypeId()).hold(item.getQuantity());
  }

  public void release(Reservation reservation) {
    for (ReservationItem item : reservation.getItems())
      pool(reservation.getPerformanceId(), item.getTypeId()).release(item.getQuantity());
  }

  public void commit(Reservation reservation) {
    for (ReservationItem item : reservation.getItems())
      pool(reservation.getPerformanceId(), item.getTypeId()).sellHeld(item.getQuantity());
  }

  public int allocatedCapacity(String performanceId) {
    return pools(performanceId).values().stream().mapToInt(CapacityPool::getCapacity).sum();
  }

  public int sold(String performanceId) {
    return pools(performanceId).values().stream().mapToInt(CapacityPool::getSold).sum();
  }

  public int held(String performanceId) {
    return pools(performanceId).values().stream().mapToInt(CapacityPool::getHeld).sum();
  }
}
