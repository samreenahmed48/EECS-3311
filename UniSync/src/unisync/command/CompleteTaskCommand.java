package unisync.command;

import unisync.model.AcademicTask;
import unisync.model.StudentData;

public class CompleteTaskCommand implements Command {

    private final StudentData data;
    private final AcademicTask task;
    private boolean executed;

    public CompleteTaskCommand(StudentData data, AcademicTask task) {
        this.data = data;
        this.task = task;
        this.executed = false;
    }

    @Override
    public void execute() {
        if (!task.isCompleted()) {
            data.completeTask(task);
            executed = task.isCompleted();
        }
    }

    @Override
    public void undo() {
        if (executed) {
            data.undoTaskCompletion(task);
            executed = false;
        }
    }
}