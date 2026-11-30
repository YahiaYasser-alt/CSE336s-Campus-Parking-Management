package campusparking.command;

public interface ParkingCommand {
    void execute();

    String getDescription();
}
