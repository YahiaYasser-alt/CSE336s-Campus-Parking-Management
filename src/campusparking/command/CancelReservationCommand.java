package campusparking.command;

import campusparking.facade.CampusParkingFacade;
import campusparking.model.Reservation;

public class CancelReservationCommand implements ParkingCommand {
    private final CampusParkingFacade facade;
    private final String reservationId;
    private Reservation updatedReservation;

    public CancelReservationCommand(CampusParkingFacade facade, String reservationId) {
        if (facade == null) {
            throw new IllegalArgumentException("Facade cannot be null.");
        }
        this.facade = facade;
        this.reservationId = reservationId;
    }

    @Override
    public void execute() {
        this.updatedReservation = facade.cancelReservation(reservationId);
    }

    @Override
    public String getDescription() {
        return String.format("CancelReservation(id=%s)", reservationId);
    }

    public Reservation getUpdatedReservation() {
        return updatedReservation;
    }
}
