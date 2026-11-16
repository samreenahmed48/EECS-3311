package unisync.factory;

import java.time.LocalDate;
import unisync.model.AcademicTask;
import unisync.model.QuizTask;

public class QuizFactory extends AcademicTaskFactory {

    @Override
    public AcademicTask createTask(
            String title,
            String courseCode,
            LocalDate dueDate,
            int estimatedHours) {

    	return new QuizTask(
    	        title, courseCode, dueDate, estimatedHours);
    }
}