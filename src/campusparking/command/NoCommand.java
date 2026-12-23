package campusparking.command;

public class NoCommand implements ParkingCommand {
    @Override
    public void execute() {
    }

    @Override
    public void undo() {
    }

    @Override
    public String getDescription() {
        return "NoCommand";
    }
}
