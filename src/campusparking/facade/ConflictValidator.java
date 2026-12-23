package campusparking.facade;

import campusparking.model.Reservation;

import java.util.List;

public class ConflictValidator {
    public void validateTimeWindow(int startHour, int endHour) {
        if (startHour < 0 || endHour > 24 || startHour >= endHour) {
            throw new IllegalArgumentException(
                    "Invalid hours (" + startHour + ":00-" + endHour + ":00): start must be less than end within 0-24");
        }
    }

    public void validateNoOverlap(String spaceId, int startHour, int endHour, List<Reservation> existingReservations) {
        for (Reservation existing : existingReservations) {
            if (!existing.isActive()) {
                continue;
            }
            if (!existing.getSpace().getSpaceId().equals(spaceId)) {
                continue;
            }
            if (startHour < existing.getEndHour() && endHour > existing.getStartHour()) {
                throw new IllegalStateException(
                        "Time conflict on " + spaceId + ": " + startHour + ":00-" + endHour + ":00"
                                + " overlaps " + existing.getReservationId()
                                + " (" + existing.getStartHour() + ":00-" + existing.getEndHour() + ":00)");
            }
        }
    }
}
