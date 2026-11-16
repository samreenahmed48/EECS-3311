package unisync.factory;

import java.time.LocalDate;
import unisync.model.AcademicTask;
import unisync.model.ExamTask;

public class ExamFactory extends AcademicTaskFactory {

    @Override
    public AcademicTask createTask(
            String title,
            String courseCode,
            LocalDate dueDate,
            int estimatedHours) {

    	return new ExamTask(
    	        title, courseCode, dueDate, estimatedHours);
    }
}