package campusparking.command;

public interface ParkingCommand {
    void execute();
    void undo();
    String getDescription();
}
