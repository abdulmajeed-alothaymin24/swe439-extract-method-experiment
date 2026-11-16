package fixture;
public class Mixed {
  private int x;
  private int y;
  public Mixed() { x = 0; }
  public void first() { x++; }
  public void second() { x++; }
  public void third() { y++; }
  public static void staticMethod() { System.out.println("excluded from course method pairs"); }
}
