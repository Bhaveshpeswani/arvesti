import unittest
from pathlib import Path
from tempfile import TemporaryDirectory
from metercheck import compare, load


class Comparison(unittest.TestCase):
    def setUp(self):
        folder = TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.old = Path(__file__).with_name("november.csv")
        self.new = Path(folder.name) / "current.csv"
        self.input = self.old.read_text(encoding="utf-8").replace("11-01", "12-01")

    def run_case(self, text):
        self.new.write_text(text, encoding="utf-8-sig")
        return list(compare(self.old, self.new))

    def test_precision_and_reset(self):
        first, second = self.run_case(self.input.replace("124.100", "124.101").replace("1800", "17"))
        self.assertEqual(first["change"], "0.001")
        self.assertEqual(second["status"], "decrease")

    def test_new_and_missing(self):
        rows = self.run_case(self.input.replace("E14", "E16"))
        self.assertEqual([r["status"] for r in rows], ["ok", "missing", "new"])

    def test_unit_change_skips_subtraction(self):
        row = self.run_case(self.input.replace("kWh", "MWh"))[1]
        self.assertNotIn("change", row)
        self.assertEqual(row["status"], "type or unit changed")

    def test_duplicate_and_malformed_rows(self):
        for text in [self.input + self.input.splitlines()[-1], self.input.replace("1800", "NaN"),
                     self.input.replace("1800", "-1"), self.input.replace("1800", "1.0001"),
                     self.input.replace("12-01", "12-02"), self.input.replace("12-01", "11-01", 1),
                     self.input.replace("12-01", "10-01"), self.input.splitlines()[0]]:
            with self.assertRaises(ValueError):
                self.run_case(text)

    def test_december_rollover(self):
        self.old = Path(__file__).with_name("december.csv")
        self.assertEqual(len(self.run_case(self.input.replace("2026-12", "2027-01"))), 2)
