# Instrument checks

This directory is measurement-tool input, not application production code or an experimental subject.

`Mixed`: three declared instance methods use `{x}`, `{x}`, `{y}`. Constructor and static method are excluded by the course instrument. P=2, Q=1, LCOM2=1.

`Empty`: two declared instance methods use no instance fields. Slide 23 explicitly makes P empty when every field set is empty. Course LCOM2=0. CK does not implement that special case.

`Neighbor` references `Mixed`, so the course instrument's symmetric project-type CBO is 1 for both classes.

The executed output is in `../instrument-validation/`; `instrument-check.json` records the assertions. On Windows, reproduce from the package root:

```cmd
java tools\Measure.java tools\instrument-fixture rechecks\instrument-fixture
```
