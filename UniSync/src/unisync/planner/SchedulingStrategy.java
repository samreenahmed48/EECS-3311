
package unisync.planner;

import java.util.List;
import unisync.model.AcademicTask;

public interface SchedulingStrategy {

    void prioritizeTasks(List<AcademicTask> tasks);

    String getName();
}
