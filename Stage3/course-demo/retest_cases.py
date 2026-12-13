import json
import os
import subprocess
from pathlib import Path
from datetime import datetime

source = Path("results/UniSync-All-10-Cases.json")

if not source.exists():
    raise SystemExit("Original evaluation file not found.")

if not os.getenv("OPENAI_API_KEY"):
    raise SystemExit("OpenAI API key is missing.")

cases = json.loads(source.read_text())

selected = ["01", "04", "05"]

timestamp = datetime.now().strftime("%Y%m%d-%H%M%S")

output_dir = Path("results/retests") / timestamp
output_dir.mkdir(parents=True, exist_ok=False)

comparisons = []

for number in selected:

    case = next(
        c for c in cases
        if c["case_number"] == number
    )

    questions = [
        item["question"]
        for item in case["interactions"]
    ]

    case_dir = output_dir / f"case-{number}"
    case_dir.mkdir()

    print("\n" + "=" * 60, flush=True)
    print(f"RETESTING CASE {number}", flush=True)
    print(case["title"], flush=True)
    print("Inputs:", len(questions), flush=True)
    print("=" * 60, flush=True)

    env = os.environ.copy()

    env["PREFLIGHT_INPUTS"] = json.dumps(questions)

    command = [
        "docker", "run", "--rm",
        "-e", "PREFLIGHT_INPUTS",
        "-e", "OPENAI_API_KEY",
        "--mount",
        f"type=bind,source={case_dir.resolve()},target=/results",
        "unisync-eval:improved",
        "python", "preflight.py"
    ]

    process = subprocess.run(
        command,
        env=env,
        capture_output=True,
        text=True
    )

    console = process.stdout + process.stderr

    print(console, flush=True)

    (case_dir / "console.txt").write_text(console)

    if (
        process.returncode != 0
        or "Preflight: execution PASS" not in console
    ):
        raise SystemExit(
            f"Case {number} execution failed. "
            "Check its console.txt file."
        )

    files = sorted(
        case_dir.glob(
            ".kuma/runs/*/submissions/step-*.json"
        )
    )

    if len(files) != len(questions):
        raise SystemExit(
            f"Unexpected response count for Case {number}."
        )

    responses = {}

    for file in files:

        submission = json.loads(file.read_text())

        responses[submission["input_id"]] = submission

    interactions = []

    for index, original in enumerate(case["interactions"]):

        step_id = f"step-{index + 1}"

        improved = responses[step_id]

        if improved.get("status") != "completed":
            raise SystemExit(
                f"Incomplete response in Case {number}."
            )

        interactions.append({
            "step_id": step_id,
            "question": original["question"],
            "original_response": (
                original["response"]["output"]
            ),
            "improved_response": improved.get("output"),
            "retest_status": improved.get("status")
        })

    comparison = {
        "case_number": number,
        "original_run_id": case["run_id"],
        "title": case["title"],
        "original_judge_status": case["judge_status"],
        "original_issues": case["issues"],
        "retest_method": "Local preflight using identical inputs",
        "original_image": "unisync-eval:stage3",
        "improved_image": "unisync-eval:improved",
        "input_count": len(questions),
        "interactions": interactions
    }

    comparisons.append(comparison)

    (case_dir / "comparison.json").write_text(
        json.dumps(
            comparison,
            indent=2,
            ensure_ascii=False
        )
    )

    print(f"Case {number} retest execution complete.")

output = output_dir / "UniSync-Retest-Comparison.json"

output.write_text(
    json.dumps(
        comparisons,
        indent=2,
        ensure_ascii=False
    )
)

print("\n" + "=" * 60)
print("ALL THREE RETESTS EXECUTED")
print("Cases retested:", len(comparisons))
print("Original evidence preserved.")
print("Saved to:", output.resolve())
print("=" * 60)
