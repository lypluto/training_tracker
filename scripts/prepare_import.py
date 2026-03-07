#!/usr/bin/env python3
"""
Prepare a CSV file for one-time import into Training Tracker.

Usage:
  # From a CSV you already have (columns: body_part, exercise, date, weight_kg)
  python3 prepare_import.py check my_data.csv

  # From a CSV with different column names or order (customize mapping below)
  python3 prepare_import.py convert my_export.csv -o training_tracker_import.csv

  # From Excel (.xlsx) - specify sheet name if needed
  python3 prepare_import.py convert my_data.xlsx -o training_tracker_import.csv

Output: training_tracker_import.csv (or -o path) in the format the app expects.
Then: adb push training_tracker_import.csv /sdcard/Android/data/com.trainingtracker/files/
"""

import argparse
import csv
import sys
from pathlib import Path

try:
    import openpyxl
except ImportError:
    openpyxl = None


def read_csv(path: Path) -> list[dict]:
    with open(path, newline="", encoding="utf-8-sig") as f:
        return list(csv.DictReader(f))


def read_xlsx(path: Path, sheet_name: str | None = None) -> list[dict]:
    if not openpyxl:
        print("Install openpyxl for Excel support: pip install openpyxl", file=sys.stderr)
        sys.exit(1)
    wb = openpyxl.load_workbook(path, read_only=True, data_only=True)
    sheet = wb[sheet_name] if sheet_name else wb.active
    rows = list(sheet.iter_rows(values_only=True))
    if not rows:
        return []
    header = [str(c).strip() for c in rows[0]]
    return [dict(zip(header, row)) for row in rows[1:] if any(r is not None for r in row)]


# Map your column names to the expected names (case-insensitive match)
COLUMN_ALIASES = {
    "body_part": ["body_part", "body part", "部位", "bodypart", "part"],
    "exercise": ["exercise", "动作", "movement", "name"],
    "date": ["date", "日期", "day", "训练日期"],
    "weight_kg": ["weight_kg", "weight (kg)", "kg", "weight", "重量", "weight_kg"],
    "weight_lb": ["weight_lb", "weight (lb)", "lb", "weight_lb"],
}


def normalize_columns(row: dict) -> dict:
    out = {}
    for canonical, aliases in COLUMN_ALIASES.items():
        for key, value in row.items():
            if key and value is not None and str(key).strip().lower() in [a.lower() for a in aliases]:
                out[canonical] = value if isinstance(value, str) else str(value).strip()
                break
    return out


def convert_to_app_format(rows: list[dict]) -> list[dict]:
    out = []
    for r in rows:
        n = normalize_columns(r)
        if n.get("body_part") and n.get("exercise") and n.get("date"):
            out.append({
                "body_part": str(n["body_part"]).strip(),
                "exercise": str(n["exercise"]).strip(),
                "date": str(n["date"]).strip(),
                "weight_kg": str(n.get("weight_kg") or "").strip(),
                "weight_lb": str(n.get("weight_lb") or "").strip(),
            })
    return out


def write_app_csv(rows: list[dict], path: Path) -> None:
    with open(path, "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=["body_part", "exercise", "date", "weight_kg", "weight_lb"])
        w.writeheader()
        for r in rows:
            w.writerow({k: r.get(k, "") for k in w.fieldnames})


def main() -> None:
    ap = argparse.ArgumentParser(description="Prepare CSV for Training Tracker one-time import")
    sub = ap.add_subparsers(dest="cmd", required=True)
    check_p = sub.add_parser("check", help="Check that a CSV has the right format")
    check_p.add_argument("input", type=Path, help="Input CSV or Excel file")
    c = sub.add_parser("convert", help="Convert your file to training_tracker_import.csv")
    c.add_argument("input", type=Path, help="Input CSV or Excel file")
    c.add_argument("-o", "--output", type=Path, default=Path("training_tracker_import.csv"))
    c.add_argument("--sheet", default=None, help="Excel sheet name (default: first sheet)")
    args = ap.parse_args()

    if args.cmd == "check":
        path = getattr(args, "input", None)
        if not path or not path.exists():
            print("Usage: prepare_import.py check <file.csv>", file=sys.stderr)
            sys.exit(1)
        path = Path(path)
        if path.suffix.lower() == ".xlsx":
            rows = read_xlsx(path)
        else:
            rows = read_csv(path)
        converted = convert_to_app_format(rows)
        print(f"Rows read: {len(rows)}, rows with body_part+exercise+date: {len(converted)}")
        if converted:
            print("Sample:", converted[0])
        return

    # convert
    path = args.input
    if not path.exists():
        print(f"File not found: {path}", file=sys.stderr)
        sys.exit(1)
    if path.suffix.lower() == ".xlsx":
        rows = read_xlsx(path, args.sheet)
    else:
        rows = read_csv(path)
    converted = convert_to_app_format(rows)
    write_app_csv(converted, args.output)
    print(f"Wrote {len(converted)} rows to {args.output}")
    print("Then run: adb push", str(args.output), "/sdcard/Android/data/com.trainingtracker/files/")


if __name__ == "__main__":
    main()
