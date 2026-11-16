import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.tools.*;

/** Study instrumentation. This file is outside every application's production source scope. */
public class Measure {
  record Item(
      String name,
      String kind,
      String file,
      long line,
      ClassTree tree,
      TreePath path,
      TypeElement element) {}

  static String q(Object value) {
    return "\"" + String.valueOf(value).replace("\"", "\"\"") + "\"";
  }

  static String csv(Object... values) {
    return Arrays.stream(values).map(Measure::q).collect(Collectors.joining(","));
  }

  static void addType(TypeMirror mirror, Set<String> dependencies) {
    if (mirror == null) return;
    if (mirror instanceof DeclaredType dt) {
      dependencies.add(((TypeElement) dt.asElement()).getQualifiedName().toString());
      for (TypeMirror arg : dt.getTypeArguments()) addType(arg, dependencies);
    } else if (mirror instanceof ArrayType at) addType(at.getComponentType(), dependencies);
  }

  static TypeElement owner(Element element) {
    while (element != null && !(element instanceof TypeElement))
      element = element.getEnclosingElement();
    return (TypeElement) element;
  }

  public static void main(String[] args) throws Exception {
    if (args.length != 2)
      throw new IllegalArgumentException(
          "Usage: java Measure.java SOURCE_DIRECTORY OUTPUT_DIRECTORY");
    Path source = Path.of(args[0]).toAbsolutePath().normalize();
    Path output = Path.of(args[1]);
    Files.createDirectories(output);
    List<Path> files;
    try (Stream<Path> paths = Files.walk(source)) {
      files = paths.filter(p -> p.toString().endsWith(".java")).sorted().toList();
    }
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    if (compiler == null) throw new IllegalStateException("A full JDK 21 is required");
    DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    try (StandardJavaFileManager manager =
        compiler.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
      JavacTask task =
          (JavacTask)
              compiler.getTask(
                  null,
                  manager,
                  diagnostics,
                  List.of("-proc:none", "--release", "21"),
                  null,
                  manager.getJavaFileObjectsFromPaths(files));
      List<CompilationUnitTree> units = new ArrayList<>();
      task.parse().forEach(units::add);
      task.analyze();
      for (Diagnostic<?> diagnostic : diagnostics.getDiagnostics()) {
        if (diagnostic.getKind() == Diagnostic.Kind.ERROR)
          throw new IllegalStateException(diagnostic.toString());
      }
      Trees trees = Trees.instance(task);
      List<Item> items = new ArrayList<>();
      for (CompilationUnitTree unit : units) {
        new TreePathScanner<Void, Void>() {
          @Override
          public Void visitClass(ClassTree node, Void unused) {
            TypeElement element = (TypeElement) trees.getElement(getCurrentPath());
            String kind = node.getSimpleName().isEmpty() ? "ANONYMOUS" : node.getKind().name();
            long pos = trees.getSourcePositions().getStartPosition(unit, node);
            items.add(
                new Item(
                    element.getQualifiedName().toString(),
                    kind,
                    source
                        .relativize(Path.of(unit.getSourceFile().toUri()))
                        .toString()
                        .replace('\\', '/'),
                    unit.getLineMap().getLineNumber(pos),
                    node,
                    getCurrentPath(),
                    element));
            return super.visitClass(node, unused);
          }
        }.scan(unit, null);
      }
      items.sort(Comparator.comparing(Item::name));
      Set<String> scope = items.stream().map(Item::name).collect(Collectors.toSet());
      Map<String, Set<String>> outgoing = new TreeMap<>();
      Map<String, List<Set<String>>> fieldsByMethod = new TreeMap<>();
      List<String> methodRows =
          new ArrayList<>(List.of(csv("class", "method", "direct_instance_fields")));
      for (Item item : items) {
        Set<String> dependencies = new TreeSet<>();
        outgoing.put(item.name(), dependencies);
        new TreePathScanner<Void, Void>() {
          void consider() {
            Element element = trees.getElement(getCurrentPath());
            if (element != null) {
              TypeElement declaring = owner(element);
              if (declaring != null) dependencies.add(declaring.getQualifiedName().toString());
              addType(element.asType(), dependencies);
            }
            addType(trees.getTypeMirror(getCurrentPath()), dependencies);
          }

          @Override
          public Void visitIdentifier(IdentifierTree node, Void unused) {
            consider();
            return super.visitIdentifier(node, unused);
          }

          @Override
          public Void visitMemberSelect(MemberSelectTree node, Void unused) {
            consider();
            return super.visitMemberSelect(node, unused);
          }
        }.scan(item.path(), null);
        dependencies.retainAll(scope);
        dependencies.remove(item.name());
        List<Set<String>> methodFields = new ArrayList<>();
        fieldsByMethod.put(item.name(), methodFields);
        for (Tree member : item.tree().getMembers()) {
          if (!(member instanceof MethodTree method)
              || method.getReturnType() == null
              || method.getModifiers().getFlags().contains(Modifier.STATIC)) continue;
          Set<String> fields = new TreeSet<>();
          new TreePathScanner<Void, Void>() {
            void consider() {
              Element e = trees.getElement(getCurrentPath());
              if (e != null
                  && e.getKind() == ElementKind.FIELD
                  && !e.getModifiers().contains(Modifier.STATIC)
                  && e.getEnclosingElement().equals(item.element()))
                fields.add(e.getSimpleName().toString());
            }

            @Override
            public Void visitIdentifier(IdentifierTree node, Void unused) {
              consider();
              return super.visitIdentifier(node, unused);
            }

            @Override
            public Void visitMemberSelect(MemberSelectTree node, Void unused) {
              consider();
              return super.visitMemberSelect(node, unused);
            }
          }.scan(new TreePath(item.path(), method), null);
          methodFields.add(fields);
          methodRows.add(
              csv(
                  item.name(),
                  method.getName()
                      + "("
                      + method.getParameters().stream()
                          .map(v -> v.getType().toString())
                          .collect(Collectors.joining(";"))
                      + ")",
                  String.join(";", fields)));
        }
      }
      List<String> inventory = new ArrayList<>(List.of(csv("class", "kind", "file", "line")));
            List<String> metrics =
                new ArrayList<>(
                    List.of(
                        csv(
                            "class",
                            "instance_methods",
                            "P_unrelated",
                            "Q_related",
                            "course_LCOM2",
                            "course_CBO_production_union",
                            "outgoing",
                            "incoming",
                            "all_field_sets_empty")));
      for (Item item : items) {
        inventory.add(csv(item.name(), item.kind(), item.file(), item.line()));
        List<Set<String>> methods = fieldsByMethod.get(item.name());
        int p = 0, q = 0;
        for (int i = 0; i < methods.size(); i++)
          for (int k = i + 1; k < methods.size(); k++) {
            if (Collections.disjoint(methods.get(i), methods.get(k))) p++;
            else q++;
          }
              boolean allEmpty = methods.stream().allMatch(Set::isEmpty);
              if (allEmpty) p = 0; // Course slide 21 explicitly defines P as empty here.
              Set<String> incoming = new TreeSet<>();
        outgoing.forEach(
            (from, targets) -> {
              if (targets.contains(item.name())) incoming.add(from);
            });
        Set<String> union = new TreeSet<>(outgoing.get(item.name()));
        union.addAll(incoming);
        metrics.add(
            csv(
                item.name(),
                methods.size(),
                p,
                q,
                Math.max(0, p - q),
                union.size(),
                String.join(";", outgoing.get(item.name())),
                      String.join(";", incoming),
                      allEmpty));
      }
      Files.write(output.resolve("class-inventory.csv"), inventory);
      Files.write(output.resolve("course-metrics.csv"), metrics);
      Files.write(output.resolve("method-field-matrix.csv"), methodRows);
      Map<String, Long> counts =
          items.stream()
              .collect(Collectors.groupingBy(Item::kind, TreeMap::new, Collectors.counting()));
      Files.writeString(
          output.resolve("class-counts.txt"), counts + "\nSOURCE_FILES=" + files.size() + "\n");
      System.out.println(counts + "; source files=" + files.size());
    }
  }
}
