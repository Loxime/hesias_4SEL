#!/usr/bin/env python3
"""Build a small, public-safe Allure result from PIT's XML report."""

import json
import sys
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

KNOWN = {"KILLED", "SURVIVED", "NO_COVERAGE", "TIMED_OUT", "MEMORY_ERROR",
         "NON_VIABLE", "RUN_ERROR", "NOT_STARTED", "STARTED"}
ERRORS = {"MEMORY_ERROR", "NON_VIABLE", "RUN_ERROR", "NOT_STARTED", "STARTED"}


def build_summary(report: Path, started: int, finished: int) -> tuple[dict, bool]:
    result = {
        "uuid": "pitest-mutations", "historyId": "pitest-mutations",
        "name": "PITest : analyse de mutations", "fullName": "pitest.mutationCoverage",
        "stage": "finished", "start": started, "stop": finished,
        "labels": [{"name": "suite", "value": "Tests de mutation"}],
        "description": "Périmètre : Slugger et JspUtils, tests unitaires associés.",
        "steps": [],
    }
    try:
        root = ET.parse(report).getroot()
        if root.tag != "mutations":
            raise ValueError("unexpected report root")
        counts = Counter(item.get("status") for item in root.findall("mutation"))
        if not counts or any(status not in KNOWN for status in counts):
            raise ValueError("missing or unknown mutation status")
        total = sum(counts.values())
        detected = counts["KILLED"] + counts["TIMED_OUT"]
        errors = sum(counts[status] for status in ERRORS)
        result["description"] += (
            f" {total} mutations générées ; {detected} détectées ({detected / total:.1%})."
            " Aucun seuil de mutation n'est imposé pour cette première mesure."
        )
        for label, value in (
            ("Mutations générées", total), ("Mutations tuées", counts["KILLED"]),
            ("Mutations survivantes", counts["SURVIVED"]),
            ("Mutations sans couverture", counts["NO_COVERAGE"]),
            ("Mutations en dépassement de délai", counts["TIMED_OUT"]),
            ("Erreurs d'analyse", errors),
        ):
            result["steps"].append({"name": f"{label} : {value}", "stage": "finished",
                                    "status": "broken" if label == "Erreurs d'analyse" and errors else "passed"})
        return result, errors == 0
    except (OSError, ET.ParseError, ValueError):
        result["description"] += " Rapport de mutations absent ou illisible."
        return result, False


def main() -> int:
    if len(sys.argv) != 5:
        print("Usage: pitest_summary.py REPORT OUTPUT START_MS STOP_MS", file=sys.stderr)
        return 2
    report, output = map(Path, sys.argv[1:3])
    result, valid = build_summary(report, int(sys.argv[3]), int(sys.argv[4]))
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, ensure_ascii=False), encoding="utf-8")
    if not valid:
        print("::error::Rapport PITest absent, illisible ou contenant une erreur d'analyse.", file=sys.stderr)
    return 0 if valid else 1


if __name__ == "__main__":
    sys.exit(main())
