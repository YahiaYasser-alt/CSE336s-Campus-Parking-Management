package campusparking.state;

import campusparking.model.Reservation;

public interface ReservationState {
    void complete(Reservation reservation);

    void cancel(Reservation reservation);

    String getStatusName();
}
