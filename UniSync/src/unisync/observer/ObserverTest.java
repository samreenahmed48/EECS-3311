package unisync.observer;

import java.time.LocalDate;

import unisync.model.AcademicTask;
import unisync.model.StudentData;
import unisync.factory.AssignmentFactory;

public class ObserverTest {

    public static void main(String[] args) {

        StudentData data = new StudentData();

        // Register observer
        TaskNotificationObserver observer =
                new TaskNotificationObserver();

        data.addObserver(observer);

        // Create task using Factory Method
        AssignmentFactory factory =
                new AssignmentFactory();

        AcademicTask task = factory.createTask(
                "Design Patterns Assignment",
                "EECS3311",
                LocalDate.of(2026, 11, 20),
                5);

        // Add task (triggers notification)
        data.addTask(task);

        // Complete task (triggers notification)
        data.completeTask(task);
    }
}