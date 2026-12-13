import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

import unisync.model.*;
import unisync.planner.*;
import unisync.factory.*;
import unisync.observer.StudentDataObserver;
import unisync.agent.*;

import java.io.IOException;
import java.util.ArrayList;
import java.time.LocalDate;

class ComponentTest {

    private final LocalDate day =
            UniSyncSession.START;

    private final StudentData data =
            UniSyncSession.initialData();

    private final WorkloadAnalyzer workload =
            new WorkloadAnalyzer();

    // Verify workload classification boundaries.
    @ParameterizedTest
    @CsvSource({
        "10,Light",
        "11,Moderate",
        "20,Moderate",
        "21,Heavy"
    })
    void levels(int hours, String expected) {

        assertEquals(
                expected,
                workload.getWorkloadLevel(hours));
    }

    // Verify overlapping and adjacent time intervals.
    @ParameterizedTest
    @CsvSource({
        "8,9,false",
        "8,10,true",
        "9,10,true",
        "10,11,false"
    })
    void overlap(int from, int to, boolean expected) {

        var a = data.getCommitments().get(0);

        var b = new Commitment(
                "Lab",
                "Class",
                day.atTime(from, 0),
                day.atTime(to, 0));

        var detector = new ConflictDetector();

        assertEquals(
                expected,
                detector.hasConflict(a, b));

        assertEquals(
                expected,
                detector.hasConflict(b, a));
    }

    // Verify weekly boundaries and completed task exclusion.
    @Test
    void weeklyWindow() {

        data.completeTask(data.getTasks().get(0));

        for (int offset : new int[]{-1, 0, 6, 7}) {

            data.addTask(
                new AssignmentFactory().createTask(
                    "Task " + offset,
                    "EECS3311",
                    day.plusDays(offset),
                    offset + 2));
        }

        assertEquals(
                10,
                workload.calculateWeeklyHours(data, day));
    }

    // Verify Factory Method and Strategy integration.
    @Test
    void strategySwitch() {

        var quiz = new QuizFactory().createTask(
                "Quiz",
                "EECS3311",
                day.plusDays(4),
                1);

        assertInstanceOf(QuizTask.class, quiz);

        data.addTask(quiz);

        var scheduler = new WeeklyScheduler();

        assertEquals(
                "Design review",
                scheduler.generateSchedule(data, day)
                        .get(0).getTaskTitle());

        scheduler.setStrategy(
                new ShortestTaskStrategy());

        assertEquals(
                "Quiz",
                scheduler.generateSchedule(data, day)
                        .get(0).getTaskTitle());
    }

    // Verify that removed observers stop receiving events.
    @Test
    void unsubscribe() {

        var events = new ArrayList<String>();

        StudentDataObserver observer = events::add;

        data.addObserver(observer);

        var task = data.getTasks().get(0);

        data.completeTask(task);

        assertEquals(1, events.size());

        data.removeObserver(observer);

        data.undoTaskCompletion(task);

        assertEquals(1, events.size());
    }

    // Simulate an unavailable model provider without API calls.
    @Test
    void providerFailure() {

        var service = new OpenAIService() {

            @Override
            public String askAI(String prompt)
                    throws IOException {

                throw new IOException("offline");
            }
        };

        var agent = new PlanningAgent(data, service);

        var error = assertThrows(
                IOException.class,
                () -> agent.askPlanningAssistant(
                        "What is due?", day));

        assertEquals("offline", error.getMessage());

        assertFalse(
                data.getTasks().get(0).isCompleted());
    }
}
