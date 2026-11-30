package campusparking.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandInvoker {
    private final List<String> commandHistory = new ArrayList<>();

    public void executeCommand(ParkingCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null.");
        }
        try {
            command.execute();
            commandHistory.add("[SUCCESS] " + command.getDescription());
        } catch (RuntimeException ex) {
            commandHistory.add("[FAILED]  " + command.getDescription() + " -> " + ex.getMessage());
            throw ex;
        }
    }

    public List<String> getCommandHistory() {
        return Collections.unmodifiableList(commandHistory);
    }
}
