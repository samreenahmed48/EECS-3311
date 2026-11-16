package unisync.model;

import java.time.LocalDate;

public class QuizTask extends AcademicTask {

    public QuizTask(
            String title,
            String courseCode,
            LocalDate dueDate,
            int estimatedHours) {

        super(title, "Quiz",
              courseCode, dueDate, estimatedHours);
    }
}