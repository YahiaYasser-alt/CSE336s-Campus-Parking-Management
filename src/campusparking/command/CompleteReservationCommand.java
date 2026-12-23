package campusparking.command;

import campusparking.facade.CampusParkingFacade;
import campusparking.model.Reservation;

public class CompleteReservationCommand implements ParkingCommand {
    private final CampusParkingFacade facade;
    private final String reservationId;
    private Reservation updatedReservation;

    public CompleteReservationCommand(CampusParkingFacade facade, String reservationId) {
        this.facade = facade;
        this.reservationId = reservationId;
    }

    @Override
    public void execute() {
        this.updatedReservation = facade.completeReservation(reservationId);
    }

    @Override
    public void undo() {
        throw new IllegalStateException("Cannot undo complete on terminal reservation " + reservationId);
    }

    @Override
    public String getDescription() {
        return "CompleteReservation(" + reservationId + ")";
    }

    public Reservation getUpdatedReservation() {
        return updatedReservation;
    }
}
