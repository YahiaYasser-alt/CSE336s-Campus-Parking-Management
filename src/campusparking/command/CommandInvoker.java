package campusparking.command;

import java.util.ArrayList;
import java.util.List;

public class CommandInvoker {
    private ParkingCommand command = new NoCommand();
    private ParkingCommand lastCommand = new NoCommand();
    private final List<String> commandHistory = new ArrayList<>();

    public void setCommand(ParkingCommand command) {
        this.command = (command != null) ? command : new NoCommand();
    }

    public void executeCommand(ParkingCommand command) {
        setCommand(command);
        try {
            this.command.execute();
            lastCommand = this.command;
            commandHistory.add("[SUCCESS] " + this.command.getDescription());
        } catch (RuntimeException ex) {
            lastCommand = new NoCommand();
            commandHistory.add("[FAILED] " + this.command.getDescription() + " -> " + ex.getMessage());
            throw ex;
        }
    }

    public void undoLastCommand() {
        ParkingCommand target = lastCommand;
        lastCommand = new NoCommand();
        try {
            target.undo();
            commandHistory.add("[UNDO] " + target.getDescription());
        } catch (RuntimeException ex) {
            commandHistory.add("[UNDO FAILED] " + target.getDescription() + " -> " + ex.getMessage());
            throw ex;
        }
    }

    public List<String> getCommandHistory() {
        return new ArrayList<>(commandHistory);
    }
}
