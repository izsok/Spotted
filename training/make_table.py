"""Osztályonkénti eredménytábla (LaTeX) a test_report.json alapján,
a ResNet50-es táblával azonos felépítésben.

    python training/make_table.py models/efficientnet_b0_ft/aloe_cactus_money_snake "EfficientNet-B0"
"""
from __future__ import annotations

import json
import sys
from pathlib import Path


def tex(s: str) -> str:
    return s.replace("_", r"\_")


def main() -> None:
    run_dir = Path(sys.argv[1])
    model_name = sys.argv[2] if len(sys.argv) > 2 else "EfficientNet-B0"
    r = json.loads((run_dir / "test_report.json").read_text())
    pc = r["per_class"]
    total = sum(m["support"] for m in pc.values())

    def avg(key: str, weighted: bool) -> float:
        if weighted:
            return sum(m[key] * m["support"] for m in pc.values()) / total
        return sum(m[key] for m in pc.values()) / len(pc)

    rows = [f"{tex(c)} & {m['precision']:.3f} & {m['recall']:.3f} & {m['f1']:.3f} & {m['support']} \\\\"
            for c, m in sorted(pc.items())]
    summary = [
        f"Accuracy & & & {r['accuracy']:.3f} & {total} \\\\",
        f"Macro avg & {avg('precision', False):.3f} & {avg('recall', False):.3f} & {avg('f1', False):.3f} & {total} \\\\",
        f"Weighted avg & {avg('precision', True):.3f} & {avg('recall', True):.3f} & {avg('f1', True):.3f} & {total} \\\\",
    ]
    lines = [
        r"\begin{table}[ht]",
        r"\centering",
        rf"\caption{{{model_name} osztályonkénti eredményei a test halmazon}}",
        r"\begin{tabular}{lrrrr}",
        r"\toprule",
        r"Osztály & Precision & Recall & F1-score & Support \\",
        r"\midrule",
        *rows,
        r"\midrule",
        *summary,
        r"\bottomrule",
        r"\end{tabular}",
        r"\end{table}",
    ]
    out = run_dir / "results_table.tex"
    out.write_text("\n".join(lines) + "\n")
    print("\n".join(lines))


if __name__ == "__main__":
    main()
