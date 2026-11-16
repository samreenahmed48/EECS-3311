package unisync.planner;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import unisync.model.Commitment;
import unisync.model.StudentData;
import unisync.model.StudySession;

public class PlanningFacade {

    private final WeeklyScheduler scheduler;
    private final WorkloadAnalyzer analyzer;
    private final ConflictDetector conflictDetector;

    public PlanningFacade() {
        scheduler = new WeeklyScheduler();
        analyzer = new WorkloadAnalyzer();
        conflictDetector = new ConflictDetector();
    }

    // STRATEGY PATTERN:
    // Allows the scheduling strategy to change.

    public void setSchedulingStrategy(SchedulingStrategy strategy) {
        scheduler.setStrategy(strategy);
    }

    public String getSchedulingStrategyName() {
        return scheduler.getStrategyName();
    }

    // FACADE PATTERN:
    // Provides a simple interface for weekly scheduling.

    public List<StudySession> generateWeeklyPlan(
            StudentData data, LocalDate weekStart) {

        return scheduler.generateSchedule(data, weekStart);
    }

    // FACADE PATTERN:
    // Provides a simple interface for workload analysis.

    public String getWeeklyWorkload(
            StudentData data, LocalDate weekStart) {

        return analyzer.generateWorkloadSummary(data, weekStart);
    }

    // FACADE PATTERN:
    // Provides a simple interface for conflict detection.

    public List<String> findConflicts(StudentData data) {

        List<String> conflicts = new ArrayList<>();
        List<Commitment> commitments = data.getCommitments();

        for (int i = 0; i < commitments.size(); i++) {

            for (int j = i + 1; j < commitments.size(); j++) {

                Commitment first = commitments.get(i);
                Commitment second = commitments.get(j);

                if (conflictDetector.hasConflict(first, second)) {

                    conflicts.add(
                            first.getTitle()
                            + " overlaps with "
                            + second.getTitle());
                }
            }
        }

        return conflicts;
    }
}