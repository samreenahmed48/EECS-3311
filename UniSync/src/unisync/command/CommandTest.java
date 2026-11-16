package unisync.command;

import java.time.LocalDate;

import unisync.factory.AssignmentFactory;
import unisync.model.AcademicTask;
import unisync.model.StudentData;
import unisync.observer.TaskNotificationObserver;

public class CommandTest {

    public static void main(String[] args) {

        StudentData data = new StudentData();

        data.addObserver(new TaskNotificationObserver());

        AcademicTask task = new AssignmentFactory().createTask(
                "Design Patterns Assignment",
                "EECS3311",
                LocalDate.of(2026, 11, 25),
                5);

        data.addTask(task);

        CommandManager manager = new CommandManager();

        Command completeCommand =
                new CompleteTaskCommand(data, task);

        System.out.println("\nBefore execution:");
        System.out.println(task);

        manager.executeCommand(completeCommand);

        System.out.println("\nAfter execution:");
        System.out.println(task);

        manager.undoLastCommand();

        System.out.println("\nAfter undo:");
        System.out.println(task);
    }
}