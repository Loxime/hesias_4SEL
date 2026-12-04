import tempfile
import unittest
from pathlib import Path

from pitest_summary import build_summary


class PitestSummaryTest(unittest.TestCase):
    def test_counts_mutations_without_hiding_survivors(self):
        with tempfile.TemporaryDirectory() as directory:
            report = Path(directory) / "mutations.xml"
            report.write_text("<mutations><mutation status='KILLED'/><mutation status='SURVIVED'/>"
                              "<mutation status='NO_COVERAGE'/><mutation status='TIMED_OUT'/></mutations>")
            result, valid = build_summary(report, 1000, 2000)
            self.assertTrue(valid)
            self.assertIn("4 mutations générées ; 2 détectées (50.0%)", result["description"])
            self.assertEqual("Mutations survivantes : 1", result["steps"][2]["name"])
            self.assertEqual("Mutations sans couverture : 1", result["steps"][3]["name"])

    def test_missing_empty_malformed_or_unknown_results_are_not_successful(self):
        with tempfile.TemporaryDirectory() as directory:
            report = Path(directory) / "mutations.xml"
            self.assertFalse(build_summary(report, 1, 2)[1])
            for content in ("<mutations/>", "<mutations>", "<mutations><mutation status='UNKNOWN'/></mutations>"):
                report.write_text(content)
                self.assertFalse(build_summary(report, 1, 2)[1])

    def test_mutation_execution_error_is_reported(self):
        with tempfile.TemporaryDirectory() as directory:
            report = Path(directory) / "mutations.xml"
            report.write_text("<mutations><mutation status='RUN_ERROR'/></mutations>")
            result, valid = build_summary(report, 1, 2)
            self.assertFalse(valid)
            self.assertEqual("broken", result["steps"][-1]["status"])


if __name__ == "__main__":
    unittest.main()
