package swe439.library;

import java.time.*;
import java.util.*;

public final class MemberRegistry {
  private final Map<String, Member> members = new LinkedHashMap<>();

  public void add(Member member) {
    if (members.putIfAbsent(member.getId(), member) != null)
      throw new IllegalArgumentException("Duplicate member");
  }

  public Member require(String id) {
    Member m = members.get(id);
    if (m == null) throw new IllegalArgumentException("Unknown member");
    return m;
  }

  public List<Member> all() {
    return List.copyOf(members.values());
  }
}
