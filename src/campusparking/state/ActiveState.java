package campusparking.state;

import campusparking.model.Reservation;

public class ActiveState implements ReservationState {
    @Override
    public void complete(Reservation reservation) {
        reservation.getSpace().markAvailable();
        reservation.setState(new CompletedState());
    }

    @Override
    public void cancel(Reservation reservation) {
        reservation.getSpace().markAvailable();
        reservation.setState(new CancelledState());
    }

    @Override
    public String getStatusName() {
        return "ACTIVE";
    }
}
