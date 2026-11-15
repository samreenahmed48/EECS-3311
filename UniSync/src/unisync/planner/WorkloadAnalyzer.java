
package unisync.planner;

import java.time.LocalDate;

import unisync.model.AcademicTask;
import unisync.model.StudentData;

public class WorkloadAnalyzer {

    public int calculateWeeklyHours(
            StudentData data, LocalDate weekStart) {

        int totalHours = 0;
        LocalDate weekEnd = weekStart.plusDays(6);

        for (AcademicTask task : data.getTasks()) {

            if (!task.isCompleted()
                    && !task.getDueDate().isBefore(weekStart)
                    && !task.getDueDate().isAfter(weekEnd)) {

                totalHours += task.getEstimatedHours();
            }
        }

        return totalHours;
    }

    public String getWorkloadLevel(int hours) {

        if (hours <= 10) {
            return "Light";
        } else if (hours <= 20) {
            return "Moderate";
        } else {
            return "Heavy";
        }
    }

    public String generateWorkloadSummary(
            StudentData data, LocalDate weekStart) {

        int hours = calculateWeeklyHours(data, weekStart);
        String level = getWorkloadLevel(hours);

        return "Weekly academic workload: " + hours
                + " hours | Level: " + level;
    }
}
