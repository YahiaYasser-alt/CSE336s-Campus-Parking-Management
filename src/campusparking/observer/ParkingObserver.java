package campusparking.observer;

import campusparking.model.Reservation;

public interface ParkingObserver {
    void onReservationEvent(String eventType, Reservation reservation, int availableSpaces, int totalSpaces);
}
