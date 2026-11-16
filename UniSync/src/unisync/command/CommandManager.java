package unisync.command;

import java.util.Stack;

public class CommandManager {

    private final Stack<Command> history = new Stack<>();

    public void executeCommand(Command command) {
        command.execute();
        history.push(command);
    }

    public void undoLastCommand() {
        if (history.isEmpty()) {
            System.out.println("No commands to undo.");
            return;
        }

        Command command = history.pop();
        command.undo();
    }

    public boolean canUndo() {
        return !history.isEmpty();
    }
}