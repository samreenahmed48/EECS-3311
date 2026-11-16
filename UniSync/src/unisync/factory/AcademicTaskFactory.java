package unisync.factory;

import java.time.LocalDate;
import unisync.model.AcademicTask;

public abstract class AcademicTaskFactory {

    public abstract AcademicTask createTask(
            String title,
            String courseCode,
            LocalDate dueDate,
            int estimatedHours);
}