package campusparking.observer;

import campusparking.model.Reservation;

public interface ParkingSubject {
    void registerObserver(ParkingObserver observer);

    void removeObserver(ParkingObserver observer);

    void notifyObservers(String eventType, Reservation reservation, int availableSpaces, int totalSpaces);
}
