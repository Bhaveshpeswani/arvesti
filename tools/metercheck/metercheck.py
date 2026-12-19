"""Compare two consecutive monthly Arvesti exports without changing either file."""
import argparse
import csv
from datetime import date
from decimal import Decimal
import json
from pathlib import Path
import re
import sys

HEADER = ["Building", "Apartment", "Meter", "Type", "Unit", "Period", "Reading"]


def load(path):
    records = {}
    period = None
    with path.open(encoding="utf-8-sig", newline="") as stream:
        rows = csv.reader(stream, strict=True)
        if next(rows, None) != HEADER:
            raise ValueError(f"{path.name} has an unexpected header")
        for line, row in enumerate(rows, 2):
            if len(row) != len(HEADER) or any(not v.strip() for v in row):
                raise ValueError(f"Missing or extra fields at record {line}")
            key = tuple(row[:3])
            if key in records:
                raise ValueError(f"Duplicate meter at record {line}")
            month = date.fromisoformat(row[5])
            if month.day != 1 or month.isoformat() != row[5] or month != (period or month):
                raise ValueError("Expected one period starting on the first day of the month")
            period = month
            if not re.fullmatch(r"[0-9]{1,12}(?:\.[0-9]{1,3})?", row[6]):
                raise ValueError(f"Invalid reading at record {line}")
            records[key] = (row[3], row[4], Decimal(row[6]))
    if not records:
        raise ValueError("No readings")
    return period, records


def compare(previous, current):
    before, old = load(previous)
    after, new = load(current)
    if (after.year - before.year) * 12 + after.month - before.month != 1:
        raise ValueError("Expected consecutive months in time order")
    for key in sorted(old.keys() | new.keys()):
        item = dict(zip(HEADER[:3], key))
        if key not in old:
            item["status"] = "new"
        elif key not in new:
            item["status"] = "missing"
        elif old[key][:2] != new[key][:2]:
            item["status"] = "type or unit changed"
        else:
            delta = new[key][2] - old[key][2]
            item.update(status="decrease" if delta < 0 else "ok",
                        change=str(delta), unit=new[key][1])
        yield item


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("previous", type=Path)
    parser.add_argument("current", type=Path)
    args = parser.parse_args()
    try:
        report = list(compare(args.previous, args.current))
    except (ValueError, OSError, csv.Error) as error:
        parser.error(str(error))
    print(json.dumps(report, ensure_ascii=False, indent=2))
    sys.exit(int(any(item["status"] != "ok" for item in report)))
