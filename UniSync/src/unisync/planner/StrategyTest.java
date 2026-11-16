package unisync.planner;

import java.time.LocalDate;
import java.util.List;

import unisync.model.AcademicTask;
import unisync.model.Course;
import unisync.model.StudentData;
import unisync.model.StudySession;

public class StrategyTest {

    public static void main(String[] args) {

        StudentData data = new StudentData();

        data.addCourse(new Course(
                "EECS3311", "Software Design"));

        // Longer assignment with an earlier deadline
        data.addTask(new AcademicTask(
                "Design Patterns Assignment",
                "Assignment",
                "EECS3311",
                LocalDate.of(2026, 11, 18),
                5));

        // Shorter assignment with a later deadline
        data.addTask(new AcademicTask(
                "Java Quiz",
                "Quiz",
                "EECS3311",
                LocalDate.of(2026, 11, 20),
                2));

        LocalDate weekStart = LocalDate.of(2026, 11, 16);

        // Strategy 1: Earliest Deadline First
        WeeklyScheduler scheduler =
                new WeeklyScheduler(
                        new EarliestDeadlineStrategy());

        System.out.println(
                "=== " + scheduler.getStrategyName() + " ===");

        List<StudySession> deadlineSessions =
                scheduler.generateSchedule(data, weekStart);

        for (StudySession session : deadlineSessions) {
            System.out.println(session);
        }

        // Strategy 2: Shortest Task First
        scheduler.setStrategy(new ShortestTaskStrategy());

        System.out.println(
                "\n=== " + scheduler.getStrategyName() + " ===");

        List<StudySession> shortestSessions =
                scheduler.generateSchedule(data, weekStart);

        for (StudySession session : shortestSessions) {
            System.out.println(session);
        }
    }
}