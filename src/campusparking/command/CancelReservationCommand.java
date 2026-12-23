package campusparking.command;

import campusparking.facade.CampusParkingFacade;
import campusparking.model.Reservation;

public class CancelReservationCommand implements ParkingCommand {
    private final CampusParkingFacade facade;
    private final String reservationId;
    private Reservation updatedReservation;

    public CancelReservationCommand(CampusParkingFacade facade, String reservationId) {
        this.facade = facade;
        this.reservationId = reservationId;
    }

    @Override
    public void execute() {
        this.updatedReservation = facade.cancelReservation(reservationId);
    }

    @Override
    public void undo() {
        throw new IllegalStateException("Cannot undo cancel on terminal reservation " + reservationId);
    }

    @Override
    public String getDescription() {
        return "CancelReservation(" + reservationId + ")";
    }

    public Reservation getUpdatedReservation() {
        return updatedReservation;
    }
}
