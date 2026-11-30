package campusparking.command;

import campusparking.facade.CampusParkingFacade;
import campusparking.model.Reservation;

public class ReserveSpaceCommand implements ParkingCommand {
    private final CampusParkingFacade facade;
    private final String driverId;
    private final String spaceId;
    private final int startHour;
    private final int endHour;
    private Reservation createdReservation;

    public ReserveSpaceCommand(CampusParkingFacade facade, String driverId, String spaceId, int startHour, int endHour) {
        if (facade == null) {
            throw new IllegalArgumentException("Facade cannot be null.");
        }
        this.facade = facade;
        this.driverId = driverId;
        this.spaceId = spaceId;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    @Override
    public void execute() {
        this.createdReservation = facade.reserveSpace(driverId, spaceId, startHour, endHour);
    }

    @Override
    public String getDescription() {
        return String.format("ReserveSpace(driver=%s, space=%s, %02d:00-%02d:00)",
                driverId, spaceId, startHour, endHour);
    }

    public Reservation getCreatedReservation() {
        return createdReservation;
    }
}
