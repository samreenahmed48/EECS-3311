package unisync.model;

import java.time.LocalDate;

public class ExamTask extends AcademicTask {

    public ExamTask(
            String title,
            String courseCode,
            LocalDate dueDate,
            int estimatedHours) {

        super(title, "Exam",
              courseCode, dueDate, estimatedHours);
    }
}