package campusparking.state;

import campusparking.model.Reservation;

public class CancelledState implements ReservationState {
    @Override
    public void complete(Reservation reservation) {
        throw new IllegalStateException("Reservation is already CANCELLED.");
    }

    @Override
    public void cancel(Reservation reservation) {
        throw new IllegalStateException("Reservation is already CANCELLED.");
    }

    @Override
    public String getStatusName() {
        return "CANCELLED";
    }
}
