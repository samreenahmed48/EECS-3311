
package unisync.planner;

import java.util.Comparator;
import java.util.List;

import unisync.model.AcademicTask;

public class ShortestTaskStrategy
        implements SchedulingStrategy {

    @Override
    public void prioritizeTasks(List<AcademicTask> tasks) {
        tasks.sort(
                Comparator.comparingInt(
                        AcademicTask::getEstimatedHours)
                        .thenComparing(AcademicTask::getDueDate));
    }

    @Override
    public String getName() {
        return "Shortest Task First";
    }
}
