import os
import json
import subprocess
from pathlib import Path
from datetime import datetime

results = Path("results")
results.mkdir(exist_ok=True)

if not os.getenv("KUMA_API_KEY", "").startswith("dfx_"):
    raise SystemExit("KUMA API key is missing or invalid.")

if not os.getenv("OPENAI_API_KEY", "").startswith("sk-"):
    raise SystemExit("OpenAI API key is missing or invalid.")

def completed_runs():
    completed = {}

    for report in results.glob("run_*.json"):
        if report.name.endswith("-case.json"):
            continue

        case_file = results / f"{report.stem}-case.json"

        if not case_file.exists():
            continue

        try:
            data = json.loads(report.read_text())
            case_data = json.loads(case_file.read_text())

            if (
                data.get("run_id") == report.stem
                and data.get("status")
                and case_data.get("origin") == "official"
            ):
                completed[report.stem] = data

        except (ValueError, OSError):
            continue

    return completed

completed = completed_runs()

print("Existing official report pairs:", len(completed), flush=True)

if "run_5694375fd3144f938aa20fdff380cbd5" not in completed:
    raise SystemExit("Original Case 01 was not found. Stopping.")

while len(completed) < 10:

    number = len(completed) + 1
    timestamp = datetime.now().strftime("%Y%m%d-%H%M%S")

    print("\n" + "=" * 60, flush=True)
    print(f"STARTING OFFICIAL CASE {number:02d}", flush=True)
    print("=" * 60, flush=True)

    env = os.environ.copy()
    env["KUMA_MAX_STEPS"] = "3"

    command = [
        "docker", "run", "--rm",
        "-e", "KUMA_API_KEY",
        "-e", "OPENAI_API_KEY",
        "-e", "KUMA_MAX_STEPS",
        "--mount",
        f"type=bind,source={results.resolve()},target=/results",
        "unisync-eval:stage3"
    ]

    log = results / f"case{number:02d}-{timestamp}.txt"

    output_lines = []

    with log.open("w") as file:
        process = subprocess.Popen(
            command,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            env=env
        )

        for line in process.stdout:
            print(line, end="", flush=True)
            file.write(line)
            file.flush()
            output_lines.append(line)

        exit_code = process.wait()

    output = "".join(output_lines)

    if exit_code != 0 or "Run state: report_ready" not in output:
        print("Evaluation incomplete. Stopping to preserve credits.")
        print("Check:", log)
        break

    updated = completed_runs()

    new_runs = set(updated) - set(completed)

    if len(new_runs) != 1:
        print("Could not verify exactly one new report pair.")
        print("Stopping for manual inspection.")
        break

    run_id = new_runs.pop()
    report = updated[run_id]

    print(f"\nCASE {number:02d} COMPLETED")
    print("Run ID:", run_id)
    print("Judge status:", report.get("status"))
    print("Issues:", len(report.get("issues", [])))
    print("Evidence gaps:", len(report.get("evidence_gaps", [])))

    completed = updated

    print(f"Progress: {len(completed)}/10", flush=True)

print("\n" + "=" * 60)
print("EVALUATION SUMMARY")
print("=" * 60)

for run_id, report in sorted(completed.items()):
    print(
        run_id,
        "| Status:", report.get("status"),
        "| Issues:", len(report.get("issues", []))
    )

print(f"\nTotal official report pairs: {len(completed)}/10")
