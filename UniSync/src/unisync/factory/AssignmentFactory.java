package unisync.factory;

import java.time.LocalDate;
import unisync.model.AcademicTask;
import unisync.model.AssignmentTask;

public class AssignmentFactory extends AcademicTaskFactory {

    @Override
    public AcademicTask createTask(
            String title,
            String courseCode,
            LocalDate dueDate,
            int estimatedHours) {

    	return new AssignmentTask(
    	        title, courseCode, dueDate, estimatedHours);
        
    }
}