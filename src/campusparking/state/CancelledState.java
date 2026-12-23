package campusparking.state;

import campusparking.model.Reservation;

public class CancelledState implements ReservationState {
    private final Reservation reservation;

    public CancelledState(Reservation reservation) {
        this.reservation = reservation;
    }

    @Override
    public void complete() {
        throw new IllegalStateException("Reservation is already CANCELLED.");
    }

    @Override
    public void cancel() {
        throw new IllegalStateException("Reservation is already CANCELLED.");
    }

    @Override
    public String getStatusName() {
        return "CANCELLED";
    }
}
