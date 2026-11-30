package campusparking.state;

import campusparking.model.Reservation;

public class CompletedState implements ReservationState {
    @Override
    public void complete(Reservation reservation) {
        throw new IllegalStateException("Reservation is already COMPLETED.");
    }

    @Override
    public void cancel(Reservation reservation) {
        throw new IllegalStateException("Reservation is already COMPLETED.");
    }

    @Override
    public String getStatusName() {
        return "COMPLETED";
    }
}
