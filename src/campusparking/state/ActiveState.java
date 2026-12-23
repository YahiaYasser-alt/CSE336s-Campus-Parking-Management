package campusparking.state;

import campusparking.model.Reservation;

public class ActiveState implements ReservationState {
    private final Reservation reservation;

    public ActiveState(Reservation reservation) {
        this.reservation = reservation;
    }

    @Override
    public void complete() {
        reservation.getSpace().markAvailable();
        reservation.setState(new CompletedState(reservation));
    }

    @Override
    public void cancel() {
        reservation.getSpace().markAvailable();
        reservation.setState(new CancelledState(reservation));
    }

    @Override
    public String getStatusName() {
        return "ACTIVE";
    }
}
