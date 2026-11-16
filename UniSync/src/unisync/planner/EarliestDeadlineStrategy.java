
package unisync.planner;

import java.util.Comparator;
import java.util.List;

import unisync.model.AcademicTask;

public class EarliestDeadlineStrategy
        implements SchedulingStrategy {

    @Override
    public void prioritizeTasks(List<AcademicTask> tasks) {
        tasks.sort(
                Comparator.comparing(AcademicTask::getDueDate));
    }

    @Override
    public String getName() {
        return "Earliest Deadline First";
    }
}
