"""Optional cross-platform hash check. Python 3, standard library only."""
from pathlib import Path
import csv
import hashlib
import sys

root = Path(__file__).resolve().parent.parent
failures = []
for slug in ("library-management", "clinic-appointments", "event-ticketing"):
    project = root / slug
    for row in csv.DictReader((project / "baseline/source-sha256.csv").open()):
        path = project / row["path"]
        if not path.exists() or hashlib.sha256(path.read_bytes()).hexdigest() != row["sha256"]:
            failures.append(f"{slug}/{row['path']}")
if failures:
    print("Missing or changed:\n" + "\n".join(failures))
    sys.exit(1)
print("PASS: all frozen source, test and Maven hashes match.")
