import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import unisync.agent.PlanningAgent;
import unisync.command.*;
import unisync.planner.*;
import unisync.model.*;

import java.time.LocalDate;

class PlannerTest {

    private final StudentData data =
            UniSyncSession.initialData();

    private final WeeklyScheduler scheduler =
            new WeeklyScheduler();

    private final LocalDate start =
            UniSyncSession.START;

    // Test 1: Scheduling and commitment boundary
    @Test
    void commitmentEndIsAvailable() {

        var plan = scheduler.generateSchedule(data, start);

        assertEquals(3, plan.size());

        assertEquals(
                start.atTime(10, 0),
                plan.get(0).getStartTime());

        assertEquals(
                start.atTime(13, 0),
                plan.get(2).getEndTime());
    }

    // Test 2: Command pattern and scheduler integration
    @Test
    void completeAndUndoRestoresPlan() {

        CommandManager manager = new CommandManager();

        manager.executeCommand(
                new CompleteTaskCommand(
                        data,
                        data.getTasks().get(0)));

        assertTrue(
                scheduler.generateSchedule(data, start)
                        .isEmpty());

        manager.undoLastCommand();

        assertEquals(
                3,
                scheduler.generateSchedule(data, start)
                        .size());

        assertFalse(manager.canUndo());
    }

    // Test 3: Overdue task handling
    @Test
    void pastDueExcluded() {

        assertTrue(
                scheduler.generateSchedule(
                        data,
                        start.plusDays(3))
                        .isEmpty());
    }

    // Test 4: Deadline boundary
    @Test
    void dueDateIncluded() {

        assertEquals(
                3,
                scheduler.generateSchedule(
                        data,
                        start.plusDays(2))
                        .size());
    }

    // Test 5: Invalid strategy validation
    @Test
    void nullStrategyRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> scheduler.setStrategy(null));
    }

    // Test 6: Invalid AI input
    @Test
    void blankQuestionRejectedBeforeNetwork() {

        PlanningAgent agent = new PlanningAgent(data);

        assertThrows(
                IllegalArgumentException.class,
                () -> agent.askPlanningAssistant(
                        " ",
                        start));
    }

    // Test 7: Independent student datasets
    @Test
    void noStateLeak() {

        data.completeTask(data.getTasks().get(0));

        StudentData freshData =
                UniSyncSession.initialData();

        assertFalse(
                freshData.getTasks()
                        .get(0)
                        .isCompleted());
    }

    // Test 8: Agent context integration
    @Test
    void contextIncludesRecords() {

        PlanningAgent agent = new PlanningAgent(data);

        String context = agent.buildContext(start);

        assertTrue(context.contains("Practice"));

        assertTrue(context.contains("Design review"));
    }
}
