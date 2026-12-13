import json
from pathlib import Path

results = Path("results")

run_ids = [
    "run_5694375fd3144f938aa20fdff380cbd5",
    "run_7a26a9c1202d4487970087308ad02d64",
    "run_4e5a40ed4824460dbe430e3f41d30fa3",
    "run_0f617291693b4b0fb4dd932ad0fd187e",
    "run_53818dd4d1244c9383afc2fe2c02f1a9",
    "run_df7385bc76f7419a9e4d096fc7f44414",
    "run_dd6add8e311341c088b81e8cd4bb7b19",
    "run_3268275e66504351ab2c198ca1522f2a",
    "run_3c45c2cf1467407597ec95c0496a9f9b",
    "run_3e9b6c8b5c3f41f59692038381226357"
]

records = []

for number, run_id in enumerate(run_ids, 1):

    case_file = results / f"{run_id}-case.json"
    report_file = results / f"{run_id}.json"

    submissions = (
        results / ".kuma" / "runs" /
        run_id / "submissions"
    )

    case_data = json.loads(case_file.read_text())
    report = json.loads(report_file.read_text())

    case = case_data["case"]
    steps = case.get("steps", [])

    responses = {}

    for file in sorted(submissions.glob("step-*.json")):

        data = json.loads(file.read_text())
        input_id = data.get("input_id")

        if input_id in responses:
            raise ValueError(f"Duplicate input: {input_id}")

        responses[input_id] = {
            "status": data.get("status"),
            "output": data.get("output"),
            "error": data.get("error"),
            "capture_status": data.get("capture_status"),
            "evidence_file": str(file)
        }

    interactions = []

    for step in steps:

        step_id = step.get("step_id")

        interactions.append({
            "step_id": step_id,
            "question": step.get("prompt"),
            "response": responses.get(step_id)
        })

    entry = {
        "case_number": f"{number:02d}",
        "run_id": run_id,
        "case_id": case.get("case_id"),
        "title": case.get("title"),
        "description": case.get("description"),
        "strategy_group": case_data.get(
            "integrity", {}
        ).get("executed_strategy_group"),
        "strategy_id": case.get("strategy_id"),
        "difficulty": case.get(
            "difficulty", report.get("difficulty")
        ),
        "input_count": len(steps),
        "submission_count": len(responses),
        "interactions": interactions,
        "judge_status": report.get("status"),
        "issues": report.get("issues", []),
        "evidence_gaps": report.get("evidence_gaps", []),
        "case_file": str(case_file),
        "report_file": str(report_file)
    }

    records.append(entry)

    matched = sum(
        item["response"] is not None
        for item in interactions
    )

    print(
        f"Case {number:02d} | "
        f"Inputs: {len(steps)} | "
        f"Matched responses: {matched} | "
        f"Judge: {report.get('status')}"
    )

    if matched != len(steps):
        print("WARNING: Missing response evidence.")

output = results / "UniSync-All-10-Cases.json"

output.write_text(
    json.dumps(records, indent=2, ensure_ascii=False)
)

print("\nExtraction complete.")
print("Cases:", len(records))
print("Total inputs:", sum(x["input_count"] for x in records))
print("Saved to:", output.resolve())
