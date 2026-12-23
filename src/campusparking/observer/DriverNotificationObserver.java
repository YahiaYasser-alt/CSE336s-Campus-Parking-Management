package campusparking.observer;

import campusparking.model.Reservation;

public class DriverNotificationObserver implements ParkingObserver {
    @Override
    public void onReservationEvent(String eventType, Reservation reservation, int availableSpaces, int totalSpaces) {
        String driverName = reservation.getDriver().getName();
        String resId = reservation.getReservationId();
        String spaceId = reservation.getSpace().getSpaceId();

        if ("CREATED".equals(eventType)) {
            System.out.println("[Driver Notification] Booking confirmed for " + driverName
                    + " (" + resId + ") at " + spaceId
                    + " (" + reservation.getStartHour() + ":00-" + reservation.getEndHour() + ":00"
                    + ", fee: $" + reservation.getFee() + ")");
        } else if ("COMPLETED".equals(eventType)) {
            System.out.println("[Driver Notification] Session completed for " + driverName
                    + " (" + resId + "). Space " + spaceId + " released.");
        } else if ("CANCELLED".equals(eventType)) {
            System.out.println("[Driver Notification] Reservation " + resId
                    + " cancelled for " + driverName + ". Space " + spaceId + " released.");
        } else {
            System.out.println("[Driver Notification] Reservation " + resId
                    + " updated (" + eventType + ") for " + driverName);
        }
    }
}
