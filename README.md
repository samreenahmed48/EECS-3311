# UniSync — Student Planner

**EECS 3311: Software Design | Stage 2**  
York University

UniSync is a Java application that helps students organize courses, assignments, quizzes, exams, and personal commitments. It provides a **Swing graphical interface**, a **command-line interface (CLI)**, deterministic planning tools, and an optional **OpenAI-powered planning assistant**.

## Features

- Add and view courses, academic tasks, and personal commitments.
- Create assignment, quiz, and exam tasks with deadlines and estimated work hours.
- Mark a task complete and undo the last task-completion action.
- Generate weekly study sessions and review estimated workload.
- Detect overlapping personal commitments.
- Choose between earliest-deadline and shortest-task scheduling strategies **in the CLI**.
- Ask an AI assistant for planning advice based on current student data.

The scheduling and conflict-checking logic runs in Java; the AI assistant explains the planning context and provides recommendations. **It does not automatically change the schedule.**

## Repository structure

```text
EECS-3311/
├── README.md
├── DEMO_CHECKLIST.md
├── .env.example
├── Stage1/                         # Stage 1 submission
├── Stage2/
│   ├── stage2-report.pdf            # Stage 2 implementation report
│   └── UniSync_UML.uxf              # Editable UMLet diagram
└── UniSync/                         # Eclipse Java project
    └── src/unisync/
        ├── Main.java                # Development/demo entry point
        ├── UniSyncGUI.java          # Swing application
        ├── UniSyncCLI.java          # Command-line application
        ├── agent/                   # PlanningAgent, OpenAIService
        ├── command/                 # Command pattern and undo
        ├── factory/                 # Academic task factories
        ├── model/                   # Courses, tasks, commitments, data
        ├── observer/                # Notifications / observers
        └── planner/                 # Scheduling, workload, conflicts
```

## Requirements

- Java JDK **17 or later** (the Eclipse project was configured with Java 23).
- Eclipse IDE for Java Developers (recommended).
- **Gson 2.15.0** JAR, added to the Java project's build path.
- For AI features only: an OpenAI API key and an internet connection.

**Important:** The existing Eclipse `.classpath` may reference a Gson JAR at a path on the developer's computer. On another computer, replace that library reference with the location of your own `gson-2.15.0.jar` in **Project → Properties → Java Build Path → Libraries**.

## Run in Eclipse

1. Open Eclipse and choose **File → Import → Existing Projects into Workspace**.
2. Select the repository's **`UniSync`** folder and finish the import.
3. Check that a JDK is configured and add **Gson 2.15.0** to the build path if Eclipse reports a missing library.
4. To start the graphical application, right-click **`UniSync/src/unisync/UniSyncGUI.java`** and choose **Run As → Java Application**.
5. To start the command-line application, run **`UniSync/src/unisync/UniSyncCLI.java`** the same way.

`Main.java` contains development/demo code and is **not** the main GUI entry point.

## Optional: Enable the AI assistant

The application uses the OpenAI Responses API with the `gpt-4.1-mini` model. It reads the API key from the **`OPENAI_API_KEY` environment variable**.

In Eclipse:

1. Open **Run → Run Configurations…**.
2. Select the Java application you are running (`UniSyncGUI` or `UniSyncCLI`).
3. Open the **Environment** tab and add a variable named `OPENAI_API_KEY` with your own key.
4. Click **Apply**, then **Run**.

On macOS/Linux, you can set the variable for a terminal session with:

```bash
export OPENAI_API_KEY='your-api-key-here'
```

Do **not** commit an actual API key, `.env` file containing secrets, or personal credentials to GitHub. The `.env.example` file is for reference; the Java application does not automatically load `.env` files.

Without an API key, the regular course/task management and deterministic planning features can still be used.

## How to try the application

1. Open the GUI and add a course through **Add Course**.
2. Add an assignment, quiz, or exam through **Add Task**.
3. Add a personal commitment such as a work shift or club meeting.
4. Open **Weekly Study Plan** to generate study sessions.
5. Use **Workload Analysis** and **Check Conflicts** to review your schedule.
6. Complete a task, then select **Undo Last Action** to restore its previous status.
7. If the API key is configured, open **AI Assistant** and ask for study-planning advice.
8. To switch scheduling strategies, use the **CLI** (this option is not available as a GUI control).

## Software design

UniSync applies five design patterns:

| Pattern | Main purpose |
| --- | --- |
| **Facade** | Provides a simpler interface to planning operations through `PlanningFacade`. |
| **Strategy** | Allows different task-prioritization approaches. |
| **Factory Method** | Creates assignment, quiz, and exam task objects. |
| **Observer** | Notifies registered observers about student-data changes. |
| **Command** | Encapsulates task completion and supports undo. |

See [`Stage2/stage2-report.pdf`](Stage2/stage2-report.pdf) for implementation details and the feature-to-code mapping. The editable class diagram is [`Stage2/UniSync_UML.uxf`](Stage2/UniSync_UML.uxf).

## Demonstrations

[Watch UniSync Demonstration Videos](https://drive.google.com/drive/folders/1RZ3Pgysy9OeY8RPunop0mm6QYQaMAETo?usp=sharing)

The Stage 2 report contains the demonstration index and any available video links. See [`DEMO_CHECKLIST.md`](DEMO_CHECKLIST.md) for the feature demonstration checklist.

## Current limitations

- Student data is stored **in memory**; it is not saved between application runs.
- The weekly plan displays study sessions rather than a fully interactive calendar.
- Automatic AI rescheduling is not implemented; AI suggestions are advisory.
- Task completion is supported, but a separate habit tracker is not implemented.
- Conflict detection focuses mainly on overlapping commitments.
- The AI assistant requires a valid API key, network access, and available API usage.

## Stage 3 — Testing and Validation

Stage 3 evaluates the deterministic components of UniSync and the behaviour of its AI planning agent using JUnit 5 and KUMA.

### Documentation

- [Stage 3 Testing and Validation Report](Stage3/stage3-report.pdf)
- [Build, Setup and Testing Instructions](Stage3/README.md)
- [Behavioural Requirements](Stage3/course-demo/requirement.md)
- [Automated Tests](Stage3/src/test/java)

### Testing Results

| Evaluation | Result |
|---|---|
| Automated JUnit tests | 20/20 passed |
| Official KUMA test cases | 10 completed |
| Official KUMA Judge results | 8 passes, 2 issues |
| Local retest cases | 3 completed |
| Regression tests | 20/20 passed |

### Supporting Evidence

- [JUnit Test Results](Stage3/evidence/junit/)
- [Local Preflight Results](Stage3/evidence/preflight/)
- [Official KUMA Evaluation Evidence](Stage3/evidence/kuma/)
- [Retest Results and Comparison](Stage3/evidence/retest/)

The Stage 3 report includes individual case analyses, identified limitations, implementation improvements and before-and-after comparisons.
