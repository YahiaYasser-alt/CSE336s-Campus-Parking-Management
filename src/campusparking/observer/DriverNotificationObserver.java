package campusparking.observer;

import campusparking.model.Reservation;

public class DriverNotificationObserver implements ParkingObserver {
    @Override
    public void onReservationEvent(String eventType, Reservation reservation, int availableSpaces, int totalSpaces) {
        String message = switch (eventType) {
            case "CREATED" -> String.format(
                    "Booking confirmed for %s (%s) at space %s (%02d:00-%02d:00, fee: $%.2f).",
                    reservation.getDriver().getName(),
                    reservation.getReservationId(),
                    reservation.getSpace().getSpaceId(),
                    reservation.getStartHour(),
                    reservation.getEndHour(),
                    reservation.getFee());
            case "COMPLETED" -> String.format(
                    "Session completed for %s (%s). Space %s is now released.",
                    reservation.getDriver().getName(),
                    reservation.getReservationId(),
                    reservation.getSpace().getSpaceId());
            case "CANCELLED" -> String.format(
                    "Reservation %s cancelled for %s. Space %s has been released.",
                    reservation.getReservationId(),
                    reservation.getDriver().getName(),
                    reservation.getSpace().getSpaceId());
            default -> String.format(
                    "Reservation %s updated [%s] for %s.",
                    reservation.getReservationId(),
                    eventType,
                    reservation.getDriver().getName());
        };
        System.out.println("  [Driver Notification] " + message);
    }
}
