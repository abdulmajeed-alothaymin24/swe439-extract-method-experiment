package swe439.clinic;

import java.time.*;
import java.util.*;

public final class ServiceCatalog {
  private final Map<String, MedicalService> services = new LinkedHashMap<>();

  public void add(MedicalService service) {
    if (services.putIfAbsent(service.getCode(), service) != null)
      throw new IllegalArgumentException("Duplicate service");
  }

  public MedicalService require(String code) {
    MedicalService s = services.get(code);
    if (s == null) throw new IllegalArgumentException("Unknown service");
    return s;
  }

  public List<MedicalService> all() {
    return List.copyOf(services.values());
  }
}
