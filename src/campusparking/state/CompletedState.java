package campusparking.state;

import campusparking.model.Reservation;

public class CompletedState implements ReservationState {
    private final Reservation reservation;

    public CompletedState(Reservation reservation) {
        this.reservation = reservation;
    }

    @Override
    public void complete() {
        throw new IllegalStateException("Reservation is already COMPLETED.");
    }

    @Override
    public void cancel() {
        throw new IllegalStateException("Reservation is already COMPLETED.");
    }

    @Override
    public String getStatusName() {
        return "COMPLETED";
    }
}
