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
    public void undo() {
        if (createdReservation != null && createdReservation.isActive()) {
            facade.cancelReservation(createdReservation.getReservationId());
        }
    }

    @Override
    public String getDescription() {
        return "ReserveSpace(" + driverId + ", " + spaceId + ", " + startHour + ":00-" + endHour + ":00)";
    }

    public Reservation getCreatedReservation() {
        return createdReservation;
    }
}
