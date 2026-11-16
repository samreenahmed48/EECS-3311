package unisync.model;

import java.time.LocalDate;

public class AssignmentTask extends AcademicTask {

    public AssignmentTask(
            String title,
            String courseCode,
            LocalDate dueDate,
            int estimatedHours) {

        super(title, "Assignment",
              courseCode, dueDate, estimatedHours);
    }
}