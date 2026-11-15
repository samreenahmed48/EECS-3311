
package unisync;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import unisync.agent.PlanningAgent;
import unisync.model.AcademicTask;
import unisync.model.Commitment;
import unisync.model.Course;
import unisync.model.StudentData;
import unisync.model.StudySession;
import unisync.planner.ConflictDetector;
import unisync.planner.WeeklyScheduler;
import unisync.planner.WorkloadAnalyzer;

public class UniSyncCLI {

    private final StudentData data;
    private final Scanner scanner;

    public UniSyncCLI(StudentData data) {
        this.data = data;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;

        while (running) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> addCourse();
                    case 2 -> viewCourses();
                    case 3 -> addTask();
                    case 4 -> viewTasks();
                    case 5 -> completeTask();
                    case 6 -> addCommitment();
                    case 7 -> viewCommitments();
                    case 8 -> generateSchedule();
                    case 9 -> analyzeWorkload();
                    case 10 -> checkConflicts();
                    case 11 -> askAI();
                    case 0 -> {
                        System.out.println("Goodbye!");
                        running = false;
                    }
                    default -> System.out.println(
                            "Invalid option. Try again.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void showMenu() {
        System.out.println("\n========== UniSync ==========");
        System.out.println("1. Add Course");
        System.out.println("2. View Courses");
        System.out.println("3. Add Academic Task");
        System.out.println("4. View Tasks");
        System.out.println("5. Mark Task as Completed");
        System.out.println("6. Add Commitment");
        System.out.println("7. View Commitments");
        System.out.println("8. Generate Weekly Study Plan");
        System.out.println("9. Analyze Weekly Workload");
        System.out.println("10. Check Scheduling Conflicts");
        System.out.println("11. Ask AI Planning Assistant");
        System.out.println("0. Exit");
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        return LocalDate.parse(
                readText(prompt + " (YYYY-MM-DD): "));
    }

    private LocalDateTime readDateTime(String prompt) {
        return LocalDateTime.parse(
                readText(prompt + " (YYYY-MM-DDTHH:MM): "));
    }

    private void addCourse() {
        String code = readText("Course code: ");
        String name = readText("Course name: ");

        if (code.isBlank() || name.isBlank()) {
            System.out.println("Course code and name cannot be empty.");
            return;
        }

        data.addCourse(new Course(code, name));
        System.out.println("Course added!");
    }

    private void viewCourses() {
        if (data.getCourses().isEmpty()) {
            System.out.println("No courses found.");
            return;
        }

        for (Course course : data.getCourses()) {
            System.out.println(course);
        }
    }

    private void addTask() {
        String title = readText("Task title: ");
        String type = readText("Type (Assignment/Quiz/Exam): ");
        String code = readText("Course code: ");
        LocalDate due = readDate("Due date");
        int hours = readInt("Estimated hours: ");

        if (title.isBlank() || code.isBlank() || hours <= 0) {
            System.out.println(
                    "Enter a title, course code, and positive hours.");
            return;
        }

        data.addTask(new AcademicTask(
                title, type, code, due, hours));

        System.out.println("Task added!");
    }

    private void viewTasks() {
        List<AcademicTask> tasks = data.getTasks();

        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        for (int i = 0; i < tasks.size(); i++) {
            System.out.println((i + 1) + ". " + tasks.get(i));
        }
    }

    private void completeTask() {
        viewTasks();

        if (data.getTasks().isEmpty()) {
            return;
        }

        int index = readInt("Task number to complete: ") - 1;
        List<AcademicTask> tasks = data.getTasks();

        if (index < 0 || index >= tasks.size()) {
            System.out.println("Invalid task number.");
            return;
        }

        tasks.get(index).markCompleted();
        System.out.println("Task completed!");
    }

    private void addCommitment() {
        String title = readText("Commitment title: ");
        String category = readText("Category: ");
        LocalDateTime start = readDateTime("Start time");
        LocalDateTime end = readDateTime("End time");

        if (!end.isAfter(start)) {
            System.out.println("End must be after start.");
            return;
        }

        data.addCommitment(new Commitment(
                title, category, start, end));

        System.out.println("Commitment added!");
    }

    private void viewCommitments() {
        if (data.getCommitments().isEmpty()) {
            System.out.println("No commitments found.");
            return;
        }

        for (Commitment commitment : data.getCommitments()) {
            System.out.println(commitment);
        }
    }

    private void generateSchedule() {
        LocalDate weekStart = readDate("Week start date");

        WeeklyScheduler scheduler = new WeeklyScheduler();
        List<StudySession> sessions =
                scheduler.generateSchedule(data, weekStart);

        if (sessions.isEmpty()) {
            System.out.println("No study sessions generated.");
            return;
        }

        for (StudySession session : sessions) {
            System.out.println(session);
        }
    }

    private void analyzeWorkload() {
        LocalDate weekStart = readDate("Week start date");

        WorkloadAnalyzer analyzer = new WorkloadAnalyzer();

        System.out.println(
                analyzer.generateWorkloadSummary(data, weekStart));
    }

    private void checkConflicts() {
        List<Commitment> commitments = data.getCommitments();
        ConflictDetector detector = new ConflictDetector();
        boolean found = false;

        for (int i = 0; i < commitments.size(); i++) {
            for (int j = i + 1; j < commitments.size(); j++) {

                if (detector.hasConflict(
                        commitments.get(i), commitments.get(j))) {

                    System.out.println("Conflict between: "
                            + commitments.get(i).getTitle()
                            + " and "
                            + commitments.get(j).getTitle());

                    found = true;
                }
            }
        }

        if (!found) {
            System.out.println("No commitment conflicts found.");
        }
    }

    // NEW: AI PLANNING ASSISTANT

    private void askAI() {
        System.out.println("\n========== AI Planning Assistant ==========");
        System.out.println(
                "Ask about your assignments, deadlines, or weekly schedule.");

        String question = readText("\nYour question: ");

        if (question.isBlank()) {
            System.out.println("Please enter a question.");
            return;
        }

        System.out.println("\nUniSync AI is thinking...\n");

        PlanningAgent agent = new PlanningAgent(data);

        try {
            String response = agent.askPlanningAssistant(
                    question,
                    LocalDate.now()
            );

            System.out.println("========== UniSync AI ==========");
            System.out.println(response);
            System.out.println("===============================");

        } catch (Exception e) {
            System.out.println(
                    "Unable to contact the AI Assistant: "
                    + e.getMessage());
        }
    }

    public static void main(String[] args) {
        StudentData data = new StudentData();
        UniSyncCLI cli = new UniSyncCLI(data);
        cli.start();
    }
}
