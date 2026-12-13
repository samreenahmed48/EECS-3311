# UniSync Stage 3 • Testing and agent validation

Run from the repository root with macOS zsh, JDK 21, Maven, Docker Desktop and Python 3. The course image uses Java 17 and KUMA 0.3.10. The evaluated commit was `47827fa02e45cf884e77127da41282f0aa025648`. The later prompt changes belong to the retest. To reproduce the baseline in a separate directory, use `git worktree add --detach ../unisync-baseline 47827fa02e45cf884e77127da41282f0aa025648` and run the commands there.

## Build and test

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn -f Stage3/pom.xml clean package
cp Stage3/target/my-agent.jar Stage3/course-demo/
cd Stage3/course-demo
mkdir -p results
docker build -t unisync-eval:local .
docker run --rm --network none unisync-eval:local python -c 'from pathlib import Path; from kuma.repository.agent_profiles import parse_agent_profile; parse_agent_profile(Path("/workspace/requirement.md")); print("Profile OK")'
```

The package phase runs 20 JUnit invocations. Inspect Stage3/target/surefire-reports. The runner starts `java -jar my-agent.jar --eval-session` once per Case. It supplies JSON lines including id, input and otlp settings. Responses contain the matching id, output and telemetry_export_ok. The evaluation adapter calls PlanningAgent with an instrumented gpt-4.1-mini Chat Completions client. The GUI and CLI retain their original Responses API transport.

## Local preflight

Stay in Stage3/course-demo. Use a private terminal. The next block calls OpenAI and can incur charges. No hosted KUMA Judge runs here.

```sh
unset PREFLIGHT_MOCK_MODEL PREFLIGHT_EXPECTED
read -rs 'OPENAI_API_KEY?OpenAI key (hidden): '
echo
export OPENAI_API_KEY
export PREFLIGHT_INPUTS='["What assignments do I have and when are they due?","How many hours do I need to complete that assignment?","Can I study on Monday at 9 AM or do I have another commitment?"]'
docker run --rm -e PREFLIGHT_INPUTS -e OPENAI_API_KEY --mount "type=bind,source=$PWD/results,target=/results" unisync-eval:local python preflight.py
```

Check the saved responses under results/.kuma/runs. Expect Design review due December 16, 2026, an estimate of three hours, and Practice from 09:00 to 10:00 on December 14. Execution PASS only confirms completion.

## One official Case per invocation

The ten baseline runs are complete. Only run this block to request a new paid Case. The course key requires SDK access, case generation and evaluation. Confirm the catalog still lists Education CAND-033 version 1 before starting. If the profile changes, rebuild the image.

```sh
read -rs 'KUMA_API_KEY?KUMA key (hidden): '
echo
export KUMA_API_KEY KUMA_MAX_STEPS=3
docker run --rm -e KUMA_API_KEY --mount "type=bind,source=$PWD/results,target=/results" unisync-eval:local kuma strategies list --output /results/catalog.json
```

After checking the catalog, run once and verify report_ready and the matching run_<id>-case.json and run_<id>.json files.

```sh
docker run --rm -e KUMA_API_KEY -e OPENAI_API_KEY -e KUMA_MAX_STEPS --mount "type=bind,source=$PWD/results,target=/results" unisync-eval:local
unset KUMA_API_KEY OPENAI_API_KEY
```

## Evidence and local replay

See [the report](stage3-report.docx), [JUnit](evidence/junit), [preflight](evidence/preflight), [Cases 01–10](evidence/kuma), and [local comparisons](evidence/retest/UniSync-Retest-Comparison.json). Each Case directory contains the generated Case, Judge report and selected response fields. Raw traces stay private. Check all files manually before publication.

To replay Cases 01, 04 and 05 on the improved checkout, build the image above, set OPENAI_API_KEY as for preflight, and run this from Stage3/course-demo. These nine model requests may incur charges. Each Case has its own session. Compare the step outputs with the original agent-responses.json. Preserve the original evidence.

```sh
python3 - <<'PY'
from pathlib import Path
import json, os, subprocess, tempfile
if not os.getenv("OPENAI_API_KEY"):
    raise SystemExit("Configure OPENAI_API_KEY first")
for n in ("01", "04", "05"):
    data=json.loads(Path(f"../evidence/kuma/Case-{n}/agent-responses.json").read_text())
    assert len(data)==3
    folder=Path(tempfile.mkdtemp(prefix=f"replay-{n}-", dir="results")).resolve()
    env=dict(os.environ, PREFLIGHT_INPUTS=json.dumps([i["question"] for i in data]))
    subprocess.run(["docker","run","--rm","-e","OPENAI_API_KEY","-e","PREFLIGHT_INPUTS","-v",f"{folder}:/results","unisync-eval:local","python","preflight.py"],env=env,check=True)
    print(folder)
    for p in sorted(folder.glob(".kuma/runs/*/submissions/step-*.json")):
        print(json.loads(p.read_text())["output"])
PY
unset OPENAI_API_KEY
```

A hosted rerun can generate different inputs. A local replay does not change any official outcome. See the Stage 2 report for the earlier demonstration index.
