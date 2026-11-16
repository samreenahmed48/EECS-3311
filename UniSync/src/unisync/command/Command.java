package unisync.command;

public interface Command {

    void execute();

    void undo();
}