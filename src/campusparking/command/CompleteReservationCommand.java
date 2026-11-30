package campusparking.command;

import campusparking.facade.CampusParkingFacade;
import campusparking.model.Reservation;

public class CompleteReservationCommand implements ParkingCommand {
    private final CampusParkingFacade facade;
    private final String reservationId;
    private Reservation updatedReservation;

    public CompleteReservationCommand(CampusParkingFacade facade, String reservationId) {
        if (facade == null) {
            throw new IllegalArgumentException("Facade cannot be null.");
        }
        this.facade = facade;
        this.reservationId = reservationId;
    }

    @Override
    public void execute() {
        this.updatedReservation = facade.completeReservation(reservationId);
    }

    @Override
    public String getDescription() {
        return String.format("CompleteReservation(id=%s)", reservationId);
    }

    public Reservation getUpdatedReservation() {
        return updatedReservation;
    }
}
